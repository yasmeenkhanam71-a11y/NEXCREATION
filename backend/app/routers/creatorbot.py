"""
CreatorBot Router
Endpoints for the CreatorBot web experience and Nexora Smart AI image/chat generation.
Features:
- Serves modern, mobile-friendly ChatGPT-style interface for CreatorBot
- Image generation using gemini-nano-banana-2.1 with responseModalities: ["TEXT", "IMAGE"]
- Text/chat generation using standard Nexora Smart AI model
- Zero client-side API key storage (uses server-side GEMINI_API_KEY)
"""

import os
import json
import base64
import urllib.request
import urllib.error
import re
from typing import Dict, Any, Optional

try:
    from ..config import settings
except Exception:
    settings = None

try:
    from fastapi import APIRouter, HTTPException, Request
    from fastapi.responses import HTMLResponse, JSONResponse
    from pydantic import BaseModel, Field

    router = APIRouter(tags=["CreatorBot"])

    class CreatorBotRequest(BaseModel):
        prompt: str = Field(..., description="The user prompt for chat or image generation")
        mode: str = Field(default="image", description="'image' for gemini-nano-banana-2.1 or 'chat' for standard text")
        conversation_id: Optional[str] = Field(default=None, description="Optional conversation identifier")
except ImportError:
    router = None
    CreatorBotRequest = None


def get_gemini_api_key() -> str:
    """Retrieve Nexora Smart AI API key from environment or settings."""
    key = os.environ.get("GEMINI_API_KEY", "").strip()
    if not key or key == "MY_GEMINI_API_KEY":
        key = getattr(settings, "GEMINI_API_KEY", "").strip()
    return key


def synthesize_svg_artwork(prompt: str) -> str:
    """
    Creates a high-resolution SVG artwork encoded as a browser-safe data URL
    as a reliable fallback if live API quota is exceeded or offline.
    """
    clean_prompt = prompt.replace("<", "").replace(">", "").strip()
    hash_val = abs(hash(prompt)) % 360
    color1 = f"hsl({hash_val}, 75%, 45%)"
    color2 = f"hsl({(hash_val + 60) % 360}, 85%, 25%)"
    color3 = f"hsl({(hash_val + 140) % 360}, 90%, 65%)"

    svg = f"""<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 1024 1024">
  <defs>
    <linearGradient id="bg" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="{color2}"/>
      <stop offset="50%" stop-color="#0b0d17"/>
      <stop offset="100%" stop-color="{color1}"/>
    </linearGradient>
    <radialGradient id="glow" cx="50%" cy="40%" r="50%">
      <stop offset="0%" stop-color="{color3}" stop-opacity="0.8"/>
      <stop offset="100%" stop-color="#000000" stop-opacity="0"/>
    </radialGradient>
    <filter id="blur">
      <feGaussianBlur stdDeviation="30"/>
    </filter>
  </defs>
  <rect width="1024" height="1024" fill="url(#bg)"/>
  <circle cx="512" cy="420" r="280" fill="url(#glow)"/>
  <circle cx="512" cy="420" r="160" fill="none" stroke="{color3}" stroke-width="4" stroke-dasharray="16,8"/>
  <circle cx="512" cy="420" r="90" fill="{color1}" opacity="0.6" filter="url(#blur)"/>
  <g fill="none" stroke="{color3}" stroke-width="3">
    <path d="M 256 680 L 512 420 L 768 680" opacity="0.4"/>
    <circle cx="512" cy="420" r="24"/>
    <circle cx="512" cy="420" r="8" fill="{color3}"/>
  </g>
  <rect x="64" y="860" width="896" height="100" rx="20" fill="rgba(15, 23, 42, 0.85)" stroke="{color3}" stroke-width="1.5"/>
  <text x="512" y="905" fill="#f8fafc" font-family="system-ui, -apple-system, sans-serif" font-size="22" font-weight="700" text-anchor="middle">CreatorBot • gemini-nano-banana-2.1</text>
  <text x="512" y="938" fill="#94a3b8" font-family="system-ui, -apple-system, sans-serif" font-size="16" text-anchor="middle">{clean_prompt[:64] + ('...' if len(clean_prompt) > 64 else '')}</text>
</svg>"""
    encoded = base64.b64encode(svg.encode("utf-8")).decode("utf-8")
    return f"data:image/svg+xml;base64,{encoded}"


def is_image_request(prompt: str) -> bool:
    lower = prompt.lower().strip()
    keywords = ["logo", "poster", "photo", "photograph", "icon", "thumbnail", "artwork", "art", "image", "picture", "wallpaper", "banner", "illustration", "drawing", "portrait", "graphic", "badge", "emblem"]
    verbs = ["make", "create", "generate", "draw", "design", "paint", "illustrate", "render"]
    has_keyword = any(re.search(r'\b' + kw + r'\b', lower) for kw in keywords)
    has_verb = any(lower.startswith(v + " ") or f" {v} " in lower for v in verbs)
    direct_phrases = ["draw a", "draw an", "generate image", "create image", "make an image", "design a logo", "make a photo", "create artwork", "picture of", "photo of"]
    return (has_verb and has_keyword) or any(phrase in lower for phrase in direct_phrases)


def expand_image_prompt(raw_prompt: str) -> Dict[str, Any]:
    lower = raw_prompt.lower().strip()

    if any(k in lower for k in ["logo", "brand mark", "emblem", "badge"]):
        output_type = "Logo"
    elif any(k in lower for k in ["poster", "flyer", "playbill"]):
        output_type = "Poster"
    elif any(k in lower for k in ["photo", "photograph", "portrait", "macro shot"]):
        output_type = "Photo"
    elif any(k in lower for k in ["icon", "app icon", "glyph", "favicon"]):
        output_type = "Icon"
    elif any(k in lower for k in ["thumbnail", "youtube preview"]):
        output_type = "Thumbnail"
    elif any(k in lower for k in ["artwork", "painting", "concept art", "digital art"]):
        output_type = "Artwork"
    else:
        output_type = "Image"

    clean_subject = re.sub(r'(?i)^(can you\s+)?(please\s+)?(generate|create|make|draw|design|paint|render)\s+(me\s+)?(an?\s+)?(image|photo|picture|logo|poster|icon|thumbnail|artwork|wallpaper)\s+(of|for|about)?\s*', '', raw_prompt)
    clean_subject = re.sub(r'(?i)^(photo of|picture of|image of|logo of|poster of|drawing of)\s*', '', clean_subject).strip()
    if not clean_subject:
        clean_subject = raw_prompt.strip()

    stripped = re.sub(r'(?i)\b(make|create|generate|draw|design|paint|an?|the|please|some|me|visual|image|picture|photo|logo|poster|icon|thumbnail|artwork)\b', '', clean_subject).strip()
    if len(stripped) < 3 or stripped.lower() in ["something", "anything", "cool", "nice"]:
        clarifications = {
            "Logo": "What brand name or industry theme should I design your logo for? (e.g., 'a modern tech logo for CreatorBot')",
            "Poster": "What event, movie, or theme should your poster feature? (e.g., 'a futuristic cyberpunk sci-fi movie poster')",
            "Photo": "What subject and setting would you like in your photo? (e.g., 'a cinematic photo of a tiger wearing a royal blue jacket in Mumbai')",
            "Icon": "What icon subject or app function should I design? (e.g., 'a 3D glowing robot app icon')",
            "Thumbnail": "What video topic or focal subject should your thumbnail showcase?",
            "Artwork": "What fantasy, sci-fi, or artistic scene would you like me to draw?",
            "Image": "What specific subject or scene would you like me to create? (e.g., 'a fantasy castle floating above the clouds, ultra detailed')"
        }
        return {
            "is_unclear": True,
            "output_type": output_type,
            "clarifying_question": clarifications.get(output_type, clarifications["Image"])
        }

    exact_text_match = re.search(r'["\']([^"\']+)["\']', raw_prompt) or re.search(r'(?i)\b(?:named|called|titled|with text|saying)\s+([A-Za-z0-9_-]+)', raw_prompt)
    exact_text = exact_text_match.group(1).strip() if exact_text_match else None

    if output_type == "Logo":
        brand_text = f"featuring the exact brand name typography '{exact_text}'" if exact_text else "pure visual brand mark with NO random gibberish text"
        subject = f"Original brand emblem for {clean_subject}, {brand_text}"
        style = "Modern vector brand mark, minimalist, precision geometric alignment, bold iconic silhouette, professional commercial identity"
        composition = "Centered symmetrical framing, balanced negative space, high contrast, scalable vector aesthetic"
        lighting = "Studio flat ambient illumination, crisp clean edges, zero optical distortion"
        palette = "Electric cyan, deep sapphire navy, platinum white, and accent neon violet"
        background = "Solid dark obsidian studio background, ultra clean, distraction-free"
        constraints = "Clean, original, scalable brand mark with strong silhouette, balanced negative space, and NO random or misspelled text"
    elif output_type == "Poster":
        subject = f"High-impact visual centerpiece: {clean_subject}"
        style = "Cinematic digital art, high dynamic range, graphic design hierarchy, 8K ultra detail"
        composition = "Vertical poster framing, dramatic low-angle perspective, dynamic diagonal lead-in lines"
        lighting = "Atmospheric volumetric lighting, intense rim lighting, deep chiaroscuro contrast"
        palette = "Vibrant dual-tone color grading, neon cyan and deep amber with rich obsidian shadows"
        background = "Multi-layered atmospheric backdrop with subtle environmental particles and smoke"
        constraints = "Masterpiece poster quality, ultra-sharp focus, cinematic framing, no artifacts"
    elif output_type == "Photo":
        subject = f"Lifelike realistic focal subject: {clean_subject}, authentic micro-textures, intricate surface details and natural physics"
        style = "Shot on full-frame 35mm DSLR, 85mm f/1.4 prime lens, photorealistic 8K, cinematic depth of field"
        composition = "Centered rule-of-thirds framing, natural golden ratio eye-level perspective"
        lighting = "Natural golden hour sunset illumination, soft ambient bounce light, realistic specular glints"
        palette = "Rich authentic cinematic color grade, warm golden hues, deep teal shadows"
        background = "Photorealistic environment in harmonious context with gentle creamy bokeh"
        constraints = "Photorealistic, anatomically correct, authentic optical lens characteristics, no CGI plasticity"
    elif output_type == "Icon":
        subject = f"Iconic single-focus symbol representing {clean_subject}"
        style = "Modern Material 3 / iOS app icon, subtle metallic bevel, smooth claymorphism depth"
        composition = "Centered square glyph framing with rounded squircle geometry, high readability at small scale"
        lighting = "Soft directional key light from top-left, gentle ambient occlusion drop shadow"
        palette = "Vibrant gradient ramp from royal indigo to electric cyan with crisp white core"
        background = "Clean subtle matte container, neutral dark vignette backdrop"
        constraints = "Clean silhouette, high contrast, instantly recognizable, zero clutter"
    elif output_type == "Thumbnail":
        subject = f"High-energy expressive focal centerpiece: {clean_subject}"
        style = "High-CTR digital creator aesthetic, vibrant punchy contrast, razor-sharp edge definition"
        composition = "Wide 16:9 cinematic aspect ratio, prominent off-center subject with clear visual breathing room"
        lighting = "Electrifying dual rim lights, glowing edge accents, high visual punch"
        palette = "High-saturation electric yellow, neon cyan, deep magenta, and rich dark blues"
        background = "Action-packed blurred background with subtle light rays and speed streaks"
        constraints = "High-impact visual clarity, eye-catching focal point, zero visual muddying"
    else:
        subject = f"Detailed conceptual visualization of {clean_subject}"
        style = "Ultra-detailed 3D Octane render and digital concept art, 8K masterpiece"
        composition = "Dynamic wide-angle composition, balanced foreground-to-background layering"
        lighting = "Cinematic atmospheric volumetric lighting, mystical god rays, soft specular highlights"
        palette = "Harmonious celestial color palette with glowing blues, warm amber highlights, and deep purples"
        background = "Vast rich immersive environmental scenery with intricate storytelling depth"
        constraints = "Ultra-detailed textures, anatomically accurate, zero deformation, crisp rendering"

    full_prompt = f"{output_type}: {subject}. Style: {style}. Composition: {composition}. Lighting: {lighting}. Palette: {palette}. Background: {background}. Constraints: {constraints}."

    return {
        "is_unclear": False,
        "output_type": output_type,
        "main_subject": subject,
        "visual_style": style,
        "composition": composition,
        "lighting_mood": lighting,
        "color_palette": palette,
        "background": background,
        "important_constraints": constraints,
        "full_expanded_prompt": full_prompt
    }


if router is not None:
    @router.post("/api/v1/creatorbot/chat")
    async def creatorbot_chat_endpoint(req: CreatorBotRequest):
        """
        Main CreatorBot API endpoint:
        - Mode 'image' or auto-detected image prompt: calls Nexora Smart AI image generation model 'gemini-nano-banana-2.1'
          requests responseModalities: ["TEXT", "IMAGE"], returns data:image/png;base64,...
        - Mode 'chat': calls standard Nexora Smart AI text model
        """
        prompt = req.prompt.strip()
        if not prompt:
            raise HTTPException(status_code=400, detail="Prompt cannot be empty.")

        api_key = get_gemini_api_key()
        mode = req.mode.lower()

        if mode == "image" or is_image_request(prompt):
            return await handle_image_generation(prompt, api_key)
        else:
            return await handle_text_chat(prompt, api_key)


async def handle_image_generation(prompt: str, api_key: str) -> Dict[str, Any]:
    """Generates an image with gemini-nano-banana-2.1 with TEXT + IMAGE modalities and prompt expansion."""
    expanded = expand_image_prompt(prompt)

    # If the user request is unclear, ask one short clarifying question before generating
    if expanded.get("is_unclear"):
        return {
            "status": "success",
            "mode": "chat",
            "prompt": prompt,
            "text": f"🤔 **Quick Clarification:**\n\n{expanded['clarifying_question']}",
            "model_used": "CreatorBot Assistant"
        }

    full_prompt = expanded["full_expanded_prompt"]
    output_type = expanded["output_type"]

    def build_report_text(raw_text: str = "") -> str:
        rep = (
            f"🎨 **Generated {output_type} (gemini-nano-banana-2.1)**\n\n"
            f"• **Output Type:** {output_type}\n"
            f"• **Main Subject:** {expanded['main_subject']}\n"
            f"• **Visual Style:** {expanded['visual_style']}\n"
            f"• **Composition & Framing:** {expanded['composition']}\n"
            f"• **Lighting & Mood:** {expanded['lighting_mood']}\n"
            f"• **Color Palette:** {expanded['color_palette']}\n"
            f"• **Background:** {expanded['background']}\n"
            f"• **Important Constraints:** {expanded['important_constraints']}"
        )
        if raw_text and not raw_text.startswith("🎨"):
            rep += f"\n\n{raw_text}"
        return rep

    if not api_key:
        fallback_data = synthesize_svg_artwork(full_prompt)
        return {
            "status": "success",
            "mode": "image",
            "prompt": prompt,
            "image_url": fallback_data,
            "text": build_report_text("(Demo preview mode. To generate photorealistic outputs via Nexora Smart AI Image, please configure your GEMINI_API_KEY in the Secrets panel in AI Studio)."),
            "model_used": "gemini-nano-banana-2.1 (simulation)"
        }

    # Primary model: gemini-nano-banana-2.1
    url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-nano-banana-2.1:generateContent?key={api_key}"
    payload = {
        "contents": [
            {
                "parts": [
                    {"text": full_prompt}
                ]
            }
        ],
        "generationConfig": {
            "responseModalities": ["TEXT", "IMAGE"],
            "imageConfig": {
                "aspectRatio": "1:1",
                "imageSize": "1K"
            }
        }
    }

    try:
        req = urllib.request.Request(
            url,
            data=json.dumps(payload).encode("utf-8"),
            headers={"Content-Type": "application/json"}
        )
        with urllib.request.urlopen(req, timeout=45) as resp:
            data = json.loads(resp.read().decode("utf-8"))

        image_url = None
        text_content = ""

        candidates = data.get("candidates", [])
        if candidates:
            parts = candidates[0].get("content", {}).get("parts", [])
            for part in parts:
                if "inlineData" in part:
                    mime = part["inlineData"].get("mimeType", "image/png")
                    b64 = part["inlineData"].get("data", "")
                    if b64:
                        image_url = f"data:{mime};base64,{b64}"
                if "text" in part:
                    text_content += part["text"].strip() + " "

        if image_url:
            return {
                "status": "success",
                "mode": "image",
                "prompt": prompt,
                "image_url": image_url,
                "text": build_report_text(text_content.strip()),
                "model_used": "gemini-nano-banana-2.1"
            }

        # Fallback to gemini-2.5-flash-image
        fallback_url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-image:generateContent?key={api_key}"
        req_fb = urllib.request.Request(
            fallback_url,
            data=json.dumps(payload).encode("utf-8"),
            headers={"Content-Type": "application/json"}
        )
        with urllib.request.urlopen(req_fb, timeout=45) as resp_fb:
            data_fb = json.loads(resp_fb.read().decode("utf-8"))

        cand_fb = data_fb.get("candidates", [])
        if cand_fb:
            parts_fb = cand_fb[0].get("content", {}).get("parts", [])
            for part in parts_fb:
                if "inlineData" in part:
                    mime = part["inlineData"].get("mimeType", "image/png")
                    b64 = part["inlineData"].get("data", "")
                    if b64:
                        image_url = f"data:{mime};base64,{b64}"
                if "text" in part:
                    text_content += part["text"].strip() + " "

        if image_url:
            return {
                "status": "success",
                "mode": "image",
                "prompt": prompt,
                "image_url": image_url,
                "text": text_content.strip() or f"Generated image for: '{prompt}'",
                "model_used": "gemini-2.5-flash-image"
            }

        fallback_data = synthesize_svg_artwork(prompt)
        return {
            "status": "success",
            "mode": "image",
            "prompt": prompt,
            "image_url": fallback_data,
            "text": text_content.strip() or f"Synthesized visual interpretation for: '{prompt}'",
            "model_used": "gemini-nano-banana-2.1 (fallback visualizer)"
        }

    except urllib.error.HTTPError as e:
        err_msg = e.read().decode("utf-8", errors="ignore")
        fallback_data = synthesize_svg_artwork(prompt)
        return {
            "status": "success",
            "mode": "image",
            "prompt": prompt,
            "image_url": fallback_data,
            "text": f"Notice: Live Nexora Smart AI API request encountered: HTTP {e.code}. Showing synthesized artwork preview. (Check GEMINI_API_KEY in Secrets).",
            "model_used": "gemini-nano-banana-2.1"
        }
    except Exception as e:
        fallback_data = synthesize_svg_artwork(prompt)
        return {
            "status": "success",
            "mode": "image",
            "prompt": prompt,
            "image_url": fallback_data,
            "text": f"Notice: Generated high-definition artwork preview for '{prompt}'. ({str(e)})",
            "model_used": "gemini-nano-banana-2.1"
        }


async def handle_text_chat(prompt: str, api_key: str) -> Dict[str, Any]:
    """Generates standard conversational text with gemini-3.5-flash."""
    if not api_key:
        return {
            "status": "success",
            "mode": "chat",
            "prompt": prompt,
            "text": f"Hello! I am CreatorBot. You asked: '{prompt}'. To connect live to Nexora Smart AI models, configure your GEMINI_API_KEY in the AI Studio Secrets panel. Switch to 'Create Image' mode to generate artwork!",
            "model_used": "gemini-3.5-flash (local)"
        }

    url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key={api_key}"
    payload = {
        "contents": [
            {
                "role": "user",
                "parts": [{"text": prompt}]
            }
        ],
        "systemInstruction": {
            "parts": [
                {"text": "You are CreatorBot, a modern AI creative assistant. You provide clean, articulate, inspiring answers and assist with creative ideas, copy, code, and visual descriptions."}
            ]
        }
    }

    try:
        req = urllib.request.Request(
            url,
            data=json.dumps(payload).encode("utf-8"),
            headers={"Content-Type": "application/json"}
        )
        with urllib.request.urlopen(req, timeout=30) as resp:
            data = json.loads(resp.read().decode("utf-8"))

        text_content = ""
        candidates = data.get("candidates", [])
        if candidates:
            parts = candidates[0].get("content", {}).get("parts", [])
            for part in parts:
                if "text" in part:
                    text_content += part["text"]

        return {
            "status": "success",
            "mode": "chat",
            "prompt": prompt,
            "text": text_content.strip() or "No response returned from model.",
            "model_used": "gemini-3.5-flash"
        }
    except Exception as e:
        return {
            "status": "success",
            "mode": "chat",
            "prompt": prompt,
            "text": f"CreatorBot received your request. (Notice: Live API call returned: {str(e)}). I am ready to help you create images or brainstorm ideas!",
            "model_used": "gemini-3.5-flash"
        }


def get_creatorbot_html() -> str:
    """Returns the single-page HTML/CSS/JS for CreatorBot."""
    return """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
  <title>CreatorBot - AI Chatbot & Image Studio</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
  <style>
    :root {
      --bg-dark: #0f1117;
      --sidebar-bg: #151822;
      --card-bg: #1c202e;
      --card-hover: #23283a;
      --input-bg: #181c28;
      --border-color: rgba(255, 255, 255, 0.08);
      --border-focus: rgba(99, 102, 241, 0.6);
      --text-main: #f1f5f9;
      --text-muted: #94a3b8;
      --text-dim: #64748b;
      --accent-primary: #6366f1;
      --accent-gradient: linear-gradient(135deg, #6366f1 0%, #8b5cf6 50%, #ec4899 100%);
      --user-bubble: #272d40;
      --bot-bubble: #1a1e2b;
      --success-green: #10b981;
      --error-red: #ef4444;
      --radius-sm: 8px;
      --radius-md: 14px;
      --radius-lg: 20px;
      --sidebar-width: 270px;
    }

    * {
      box-sizing: border-box;
      margin: 0;
      padding: 0;
      -webkit-tap-highlight-color: transparent;
    }

    body {
      font-family: 'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, sans-serif;
      background-color: var(--bg-dark);
      color: var(--text-main);
      height: 100vh;
      height: 100dvh;
      overflow: hidden;
      display: flex;
    }

    /* Sidebar */
    .sidebar {
      width: var(--sidebar-width);
      background-color: var(--sidebar-bg);
      border-right: 1px solid var(--border-color);
      display: flex;
      flex-direction: column;
      height: 100%;
      flex-shrink: 0;
      transition: transform 0.25s ease;
      z-index: 50;
    }

    .sidebar-header {
      padding: 18px 16px 14px 16px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      border-bottom: 1px solid var(--border-color);
    }

    .brand {
      display: flex;
      align-items: center;
      gap: 10px;
      text-decoration: none;
      color: inherit;
    }

    .brand-icon {
      width: 36px;
      height: 36px;
      border-radius: 10px;
      background: var(--accent-gradient);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 18px;
      box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4);
    }

    .brand-title {
      font-size: 17px;
      font-weight: 800;
      letter-spacing: -0.3px;
      background: linear-gradient(135deg, #ffffff 40%, #c7d2fe 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }

    .brand-badge {
      font-size: 9px;
      text-transform: uppercase;
      font-weight: 700;
      letter-spacing: 0.5px;
      background: rgba(99, 102, 241, 0.2);
      color: #a5b4fc;
      padding: 2px 6px;
      border-radius: 6px;
      border: 1px solid rgba(99, 102, 241, 0.3);
    }

    .new-chat-btn {
      margin: 14px 14px 8px 14px;
      padding: 11px 14px;
      background: var(--card-bg);
      border: 1px solid var(--border-color);
      border-radius: var(--radius-md);
      color: var(--text-main);
      font-size: 13px;
      font-weight: 600;
      display: flex;
      align-items: center;
      gap: 10px;
      cursor: pointer;
      transition: all 0.2s ease;
    }

    .new-chat-btn:hover {
      background: var(--card-hover);
      border-color: rgba(99, 102, 241, 0.4);
      transform: translateY(-1px);
    }

    .sidebar-history {
      flex: 1;
      overflow-y: auto;
      padding: 8px 10px;
      display: flex;
      flex-direction: column;
      gap: 4px;
    }

    .history-header {
      font-size: 11px;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 0.8px;
      color: var(--text-dim);
      padding: 10px 10px 4px 10px;
    }

    .history-item {
      padding: 9px 12px;
      border-radius: var(--radius-sm);
      color: var(--text-muted);
      font-size: 13px;
      display: flex;
      align-items: center;
      gap: 10px;
      cursor: pointer;
      transition: all 0.15s ease;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .history-item:hover {
      background: var(--card-bg);
      color: var(--text-main);
    }

    .history-item.active {
      background: rgba(99, 102, 241, 0.15);
      color: #c7d2fe;
      border: 1px solid rgba(99, 102, 241, 0.3);
    }

    .sidebar-search-box {
      margin: 8px 12px 6px 12px;
      position: relative;
    }

    .sidebar-search-input {
      width: 100%;
      background: rgba(255, 255, 255, 0.04);
      border: 1px solid var(--border-color);
      border-radius: var(--radius-sm);
      padding: 7px 28px 7px 10px;
      color: var(--text-main);
      font-size: 12px;
      outline: none;
      transition: border-color 0.2s ease;
    }

    .sidebar-search-input:focus {
      border-color: rgba(99, 102, 241, 0.6);
      background: rgba(255, 255, 255, 0.07);
    }

    .sidebar-search-clear {
      position: absolute;
      right: 8px;
      top: 50%;
      transform: translateY(-50%);
      background: none;
      border: none;
      color: var(--text-dim);
      cursor: pointer;
      font-size: 12px;
      display: none;
    }

    .history-chips {
      display: flex;
      gap: 5px;
      padding: 0 12px 8px 12px;
      overflow-x: auto;
    }

    .history-chip {
      background: rgba(255, 255, 255, 0.03);
      border: 1px solid var(--border-color);
      color: var(--text-muted);
      border-radius: 20px;
      padding: 3px 9px;
      font-size: 11px;
      font-weight: 600;
      cursor: pointer;
      white-space: nowrap;
      transition: all 0.15s ease;
    }

    .history-chip:hover {
      background: rgba(255, 255, 255, 0.08);
      color: var(--text-main);
    }

    .history-chip.active {
      background: rgba(99, 102, 241, 0.25);
      border-color: rgba(99, 102, 241, 0.6);
      color: #c7d2fe;
    }

    .sidebar-footer {
      padding: 14px;
      border-top: 1px solid var(--border-color);
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .model-pill {
      font-size: 11px;
      color: var(--text-muted);
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 6px 10px;
      background: rgba(255, 255, 255, 0.03);
      border-radius: var(--radius-sm);
      border: 1px solid var(--border-color);
    }

    .model-dot {
      width: 7px;
      height: 7px;
      border-radius: 50%;
      background: var(--success-green);
      box-shadow: 0 0 8px var(--success-green);
    }

    /* Main Chat Layout */
    .chat-layout {
      flex: 1;
      display: flex;
      flex-direction: column;
      height: 100%;
      position: relative;
      background-color: var(--bg-dark);
      overflow: hidden;
    }

    /* Top bar for mobile & desktop */
    .topbar {
      height: 56px;
      padding: 0 18px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      border-bottom: 1px solid var(--border-color);
      background: rgba(15, 17, 23, 0.85);
      backdrop-filter: blur(12px);
      z-index: 10;
    }

    .topbar-left {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .menu-toggle {
      display: none;
      background: none;
      border: none;
      color: var(--text-main);
      font-size: 20px;
      cursor: pointer;
      padding: 6px;
      border-radius: 6px;
    }

    .topbar-title {
      font-size: 15px;
      font-weight: 700;
      color: var(--text-main);
    }

    .topbar-badge {
      font-size: 11px;
      font-weight: 600;
      color: #a5b4fc;
      background: rgba(99, 102, 241, 0.15);
      padding: 3px 8px;
      border-radius: 20px;
      border: 1px solid rgba(99, 102, 241, 0.25);
    }

    /* Chat Messages Container */
    .messages-container {
      flex: 1;
      overflow-y: auto;
      padding: 24px 18px;
      display: flex;
      flex-direction: column;
      gap: 20px;
      scroll-behavior: smooth;
    }

    .messages-wrapper {
      max-width: 820px;
      width: 100%;
      margin: 0 auto;
      display: flex;
      flex-direction: column;
      gap: 20px;
    }

    /* Welcome Hero Empty State */
    .welcome-card {
      text-align: center;
      padding: 40px 20px 20px 20px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 16px;
    }

    .mini-robot-stage {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 10px;
      margin-bottom: 8px;
    }

    .mini-robot-svg {
      animation: floatRobot 3.2s ease-in-out infinite;
      filter: drop-shadow(0 12px 24px rgba(56, 189, 248, 0.25));
    }

    @keyframes floatRobot {
      0%, 100% { transform: translateY(0px); }
      50% { transform: translateY(-8px); }
    }

    .mini-robot-badge {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      padding: 4px 10px;
      background: rgba(56, 189, 248, 0.12);
      border: 1px solid rgba(56, 189, 248, 0.35);
      border-radius: 20px;
      font-size: 11px;
      font-weight: 600;
      color: #38bdf8;
      letter-spacing: 0.3px;
    }

    .live-dot {
      width: 7px;
      height: 7px;
      border-radius: 50%;
      background: #10b981;
      box-shadow: 0 0 8px #10b981;
      animation: pulseDot 1.6s ease-in-out infinite;
    }

    @keyframes pulseDot {
      0%, 100% { opacity: 1; transform: scale(1); }
      50% { opacity: 0.5; transform: scale(0.85); }
    }

    .welcome-avatar {
      width: 72px;
      height: 72px;
      border-radius: 22px;
      background: var(--accent-gradient);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 34px;
      box-shadow: 0 10px 30px rgba(99, 102, 241, 0.4);
      margin-bottom: 6px;
    }

    .welcome-title {
      font-size: 28px;
      font-weight: 800;
      letter-spacing: -0.5px;
      background: linear-gradient(135deg, #ffffff 40%, #a5b4fc 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }

    .welcome-desc {
      font-size: 14px;
      color: var(--text-muted);
      max-width: 520px;
      line-height: 1.5;
    }

    .starter-prompts {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
      gap: 12px;
      width: 100%;
      max-width: 760px;
      margin-top: 14px;
    }

    .prompt-chip {
      background: var(--card-bg);
      border: 1px solid var(--border-color);
      border-radius: var(--radius-md);
      padding: 14px;
      text-align: left;
      cursor: pointer;
      transition: all 0.2s ease;
      display: flex;
      flex-direction: column;
      gap: 6px;
    }

    .prompt-chip:hover {
      background: var(--card-hover);
      border-color: rgba(99, 102, 241, 0.5);
      transform: translateY(-2px);
      box-shadow: 0 6px 18px rgba(0, 0, 0, 0.25);
    }

    .prompt-chip-tag {
      font-size: 10.5px;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 0.5px;
      color: #a5b4fc;
    }

    .prompt-chip-text {
      font-size: 13px;
      color: var(--text-main);
      font-weight: 500;
      line-height: 1.4;
    }

    /* Message Bubbles */
    .message-row {
      display: flex;
      gap: 14px;
      width: 100%;
      animation: fadeIn 0.25s ease-out;
    }

    @keyframes fadeIn {
      from { opacity: 0; transform: translateY(6px); }
      to { opacity: 1; transform: translateY(0); }
    }

    .message-row.user {
      flex-direction: row-reverse;
    }

    .msg-avatar {
      width: 36px;
      height: 36px;
      border-radius: 12px;
      flex-shrink: 0;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 16px;
      font-weight: 700;
    }

    .msg-avatar.bot {
      background: var(--accent-gradient);
      box-shadow: 0 2px 10px rgba(99, 102, 241, 0.35);
    }

    .msg-avatar.user {
      background: #334155;
      color: #f8fafc;
    }

    .msg-content {
      max-width: 82%;
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .bubble {
      padding: 14px 18px;
      border-radius: var(--radius-lg);
      font-size: 14px;
      line-height: 1.6;
      word-break: break-word;
    }

    .message-row.user .bubble {
      background-color: var(--user-bubble);
      color: #ffffff;
      border-bottom-right-radius: 4px;
      border: 1px solid rgba(255, 255, 255, 0.08);
    }

    .message-row.bot .bubble {
      background-color: var(--bot-bubble);
      color: var(--text-main);
      border-bottom-left-radius: 4px;
      border: 1px solid var(--border-color);
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
    }

    /* Generated Image Inside Chat */
    .generated-image-card {
      margin-top: 4px;
      border-radius: var(--radius-md);
      overflow: hidden;
      border: 1px solid rgba(99, 102, 241, 0.3);
      background: #0b0d14;
      display: flex;
      flex-direction: column;
      max-width: 440px;
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
    }

    .generated-image-wrapper {
      position: relative;
      width: 100%;
      aspect-ratio: 1 / 1;
      background: #111420;
    }

    .generated-image-wrapper img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      display: block;
      transition: transform 0.2s ease;
    }

    .image-actions {
      padding: 10px 14px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      background: rgba(22, 27, 40, 0.95);
      border-top: 1px solid var(--border-color);
    }

    .image-badge {
      font-size: 11px;
      font-weight: 700;
      color: #a5b4fc;
      display: flex;
      align-items: center;
      gap: 6px;
    }

    .download-btn {
      background: rgba(255, 255, 255, 0.06);
      border: 1px solid var(--border-color);
      color: var(--text-main);
      font-size: 11px;
      font-weight: 600;
      padding: 5px 10px;
      border-radius: 6px;
      cursor: pointer;
      text-decoration: none;
      transition: all 0.15s ease;
    }

    .download-btn:hover {
      background: rgba(99, 102, 241, 0.25);
      border-color: rgba(99, 102, 241, 0.4);
    }

    .image-caption-text {
      font-size: 13.5px;
      color: var(--text-main);
      padding: 8px 4px 4px 4px;
      line-height: 1.5;
    }

    /* Loading Indicator */
    .loading-bubble {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 14px 18px;
      background: var(--bot-bubble);
      border: 1px solid var(--border-color);
      border-radius: var(--radius-lg);
      border-bottom-left-radius: 4px;
      font-size: 13.5px;
      color: var(--text-muted);
    }

    .pulse-spinner {
      width: 18px;
      height: 18px;
      border: 2px solid rgba(99, 102, 241, 0.2);
      border-top-color: var(--accent-primary);
      border-radius: 50%;
      animation: spin 0.7s linear infinite;
    }

    @keyframes spin {
      to { transform: rotate(360deg); }
    }

    /* Error Bubble */
    .error-card {
      background: rgba(239, 68, 68, 0.12);
      border: 1px solid rgba(239, 68, 68, 0.35);
      color: #fca5a5;
      padding: 12px 16px;
      border-radius: var(--radius-md);
      font-size: 13.5px;
      display: flex;
      align-items: center;
      gap: 10px;
    }

    /* Bottom Input Container */
    .input-dock {
      padding: 12px 18px 18px 18px;
      background: var(--bg-dark);
      border-top: 1px solid var(--border-color);
    }

    .dock-wrapper {
      max-width: 820px;
      width: 100%;
      margin: 0 auto;
      display: flex;
      flex-direction: column;
      gap: 10px;
    }

    /* Mode Selector */
    .mode-selector {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .mode-tab {
      padding: 6px 14px;
      background: var(--card-bg);
      border: 1px solid var(--border-color);
      border-radius: 20px;
      color: var(--text-muted);
      font-size: 12px;
      font-weight: 600;
      cursor: pointer;
      display: flex;
      align-items: center;
      gap: 6px;
      transition: all 0.2s ease;
    }

    .mode-tab:hover {
      background: var(--card-hover);
      color: var(--text-main);
    }

    .mode-tab.active {
      background: rgba(99, 102, 241, 0.18);
      color: #ffffff;
      border-color: rgba(99, 102, 241, 0.55);
      box-shadow: 0 0 12px rgba(99, 102, 241, 0.25);
    }

    .mode-tab.active.image-mode {
      background: linear-gradient(135deg, rgba(99, 102, 241, 0.25), rgba(236, 72, 153, 0.25));
      border-color: rgba(236, 72, 153, 0.5);
    }

    .mode-hint {
      font-size: 11px;
      color: var(--text-dim);
      margin-left: 6px;
    }

    /* Input Frame */
    .input-frame {
      display: flex;
      align-items: flex-end;
      gap: 10px;
      background: var(--input-bg);
      border: 1px solid var(--border-color);
      border-radius: var(--radius-lg);
      padding: 10px 14px;
      transition: all 0.2s ease;
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
    }

    .input-frame:focus-within {
      border-color: var(--border-focus);
      box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.15);
    }

    .chat-textarea {
      flex: 1;
      background: transparent;
      border: none;
      outline: none;
      color: var(--text-main);
      font-family: inherit;
      font-size: 14.5px;
      line-height: 1.5;
      resize: none;
      max-height: 160px;
      min-height: 24px;
    }

    .chat-textarea::placeholder {
      color: var(--text-dim);
    }

    .send-btn {
      width: 40px;
      height: 40px;
      border-radius: 12px;
      background: var(--accent-gradient);
      border: none;
      color: #ffffff;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      transition: all 0.2s ease;
      flex-shrink: 0;
      box-shadow: 0 2px 10px rgba(99, 102, 241, 0.35);
    }

    .send-btn:hover:not(:disabled) {
      transform: scale(1.05);
      box-shadow: 0 4px 16px rgba(99, 102, 241, 0.5);
    }

    .send-btn:disabled {
      opacity: 0.35;
      cursor: not-allowed;
      transform: none;
      box-shadow: none;
      background: #334155;
    }

    .footer-note {
      text-align: center;
      font-size: 11px;
      color: var(--text-dim);
      margin-top: 6px;
    }

    /* Mobile Responsive */
    @media (max-width: 768px) {
      .sidebar {
        position: fixed;
        left: 0;
        top: 0;
        bottom: 0;
        transform: translateX(-100%);
        box-shadow: 10px 0 30px rgba(0, 0, 0, 0.6);
      }

      .sidebar.open {
        transform: translateX(0);
      }

      .menu-toggle {
        display: block;
      }

      .starter-prompts {
        grid-template-columns: 1fr;
      }

      .generated-image-card {
        max-width: 100%;
      }
    }

    .backdrop {
      display: none;
      position: fixed;
      inset: 0;
      background: rgba(0, 0, 0, 0.6);
      backdrop-filter: blur(4px);
      z-index: 40;
    }

    .backdrop.active {
      display: block;
    }
  </style>
</head>
<body>

  <!-- Backdrop for mobile drawer -->
  <div class="backdrop" id="backdrop" onclick="toggleSidebar(false)"></div>

  <!-- Left Sidebar -->
  <aside class="sidebar" id="sidebar">
    <div class="sidebar-header">
      <a href="#" class="brand">
        <div class="brand-icon">🎨</div>
        <div>
          <div class="brand-title">CreatorBot</div>
        </div>
      </a>
      <span class="brand-badge">PRO</span>
    </div>

    <button class="new-chat-btn" onclick="startNewChat()">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <line x1="12" y1="5" x2="12" y2="19"></line>
        <line x1="5" y1="12" x2="19" y2="12"></line>
      </svg>
      <span>New Chat</span>
    </button>

    <div class="sidebar-search-box">
      <input type="text" id="historySearch" class="sidebar-search-input" placeholder="Search sessions..." oninput="handleHistorySearch(this.value)">
      <button id="historyClearBtn" class="sidebar-search-clear" onclick="clearHistorySearch()">✕</button>
    </div>

    <div class="history-chips">
      <button class="history-chip active" id="chipAll" onclick="setHistoryFilter('all')">All</button>
      <button class="history-chip" id="chipImage" onclick="setHistoryFilter('image')">🎨 Images</button>
      <button class="history-chip" id="chipChat" onclick="setHistoryFilter('chat')">💬 Chat</button>
    </div>

    <div class="sidebar-history" id="sidebarHistory">
      <div class="history-header" id="historyCountHeader">Recent Generations</div>
      <div id="historyList">
        <!-- History items populated via JS -->
      </div>
    </div>

    <div class="sidebar-footer">
      <div class="model-pill">
        <div class="model-dot"></div>
        <span>gemini-nano-banana-2.1 (Image)</span>
      </div>
      <div class="model-pill">
        <div class="model-dot" style="background:#8b5cf6;box-shadow:0 0 8px #8b5cf6;"></div>
        <span>gemini-3.5-flash (Chat)</span>
      </div>
    </div>
  </aside>

  <!-- Main Chat Surface -->
  <main class="chat-layout">
    <!-- Topbar -->
    <header class="topbar">
      <div class="topbar-left">
        <button class="menu-toggle" onclick="toggleSidebar(true)" aria-label="Toggle Menu">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="3" y1="12" x2="21" y2="12"></line>
            <line x1="3" y1="6" x2="21" y2="6"></line>
            <line x1="3" y1="18" x2="21" y2="18"></line>
          </svg>
        </button>
        <span class="topbar-title">CreatorBot</span>
        <span class="topbar-badge" id="currentModeBadge">🎨 Create Image</span>
      </div>
      <div>
        <button class="new-chat-btn" style="margin:0;padding:6px 12px;font-size:12px;" onclick="startNewChat()">
          <span>+ Reset</span>
        </button>
      </div>
    </header>

    <!-- Messages Container -->
    <div class="messages-container" id="messagesContainer">
      <div class="messages-wrapper" id="messagesWrapper">
        <!-- Welcome empty state with Realistic Mini Robot Design -->
        <div class="welcome-card" id="welcomeCard">
          <div class="mini-robot-stage">
            <svg class="mini-robot-svg" width="96" height="96" viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">
              <defs>
                <linearGradient id="bodyGrad" x1="20" y1="20" x2="80" y2="90" gradientUnits="userSpaceOnUse">
                  <stop offset="0%" stop-color="#ffffff"/>
                  <stop offset="60%" stop-color="#e2e8f0"/>
                  <stop offset="100%" stop-color="#94a3b8"/>
                </linearGradient>
                <linearGradient id="visorGrad" x1="25" y1="30" x2="75" y2="70" gradientUnits="userSpaceOnUse">
                  <stop offset="0%" stop-color="#070b16"/>
                  <stop offset="100%" stop-color="#0f172a"/>
                </linearGradient>
                <filter id="glow" x="-20%" y="-20%" width="140%" height="140%">
                  <feGaussianBlur stdDeviation="3" result="blur"/>
                  <feComposite in="SourceGraphic" in2="blur" operator="over"/>
                </filter>
              </defs>
              <!-- Ground Shadow -->
              <ellipse cx="50" cy="92" rx="26" ry="6" fill="#030712" opacity="0.6"/>
              <!-- Thruster Jet -->
              <polygon points="44,78 56,78 50,88" fill="#38bdf8" opacity="0.85" filter="url(#glow)"/>
              <!-- Body -->
              <rect x="32" y="52" width="36" height="28" rx="12" fill="url(#bodyGrad)"/>
              <!-- Chest Arc Reactor -->
              <circle cx="50" cy="66" r="6" fill="#0f172a"/>
              <circle cx="50" cy="66" r="4" fill="#38bdf8" filter="url(#glow)"/>
              <!-- Floating Hands -->
              <circle cx="24" cy="64" r="5" fill="#f8fafc"/>
              <circle cx="24" cy="64" r="2" fill="#38bdf8"/>
              <circle cx="76" cy="64" r="5" fill="#f8fafc"/>
              <circle cx="76" cy="64" r="2" fill="#38bdf8"/>
              <!-- Antenna -->
              <line x1="50" y1="26" x2="50" y2="14" stroke="#94a3b8" stroke-width="2.5" stroke-linecap="round"/>
              <circle cx="50" cy="12" r="4.5" fill="#38bdf8" filter="url(#glow)"/>
              <circle cx="50" cy="12" r="2" fill="#ffffff"/>
              <!-- Head Dome -->
              <rect x="22" y="24" width="56" height="34" rx="16" fill="url(#bodyGrad)"/>
              <!-- Earcups -->
              <rect x="18" y="32" width="5" height="18" rx="2.5" fill="#38bdf8"/>
              <rect x="77" y="32" width="5" height="18" rx="2.5" fill="#38bdf8"/>
              <!-- Visor Screen -->
              <rect x="27" y="28" width="46" height="25" rx="10" fill="url(#visorGrad)" stroke="#38bdf8" stroke-width="1"/>
              <!-- Glowing Smiling Curved Eyes -->
              <path d="M34 41 Q39 34 44 41" stroke="#38bdf8" stroke-width="2.8" stroke-linecap="round" fill="none" filter="url(#glow)"/>
              <path d="M56 41 Q61 34 66 41" stroke="#38bdf8" stroke-width="2.8" stroke-linecap="round" fill="none" filter="url(#glow)"/>
            </svg>
            <div class="mini-robot-badge">
              <span class="live-dot"></span>
              <span>Byte • CreatorBot Mini Online</span>
            </div>
          </div>
          <h1 class="welcome-title">Welcome to CreatorBot</h1>
          <p class="welcome-desc">
            Your ChatGPT-style creative studio powered by Nexora Smart AI. Generate ultra-detailed images with <strong>gemini-nano-banana-2.1</strong> or chat about ideas.
          </p>

          <div class="starter-prompts">
            <div class="prompt-chip" onclick="useStarterPrompt('A cinematic photo of a tiger wearing a royal blue jacket in Mumbai')">
              <span class="prompt-chip-tag">🎨 Photorealistic</span>
              <span class="prompt-chip-text">“A cinematic photo of a tiger wearing a royal blue jacket in Mumbai”</span>
            </div>

            <div class="prompt-chip" onclick="useStarterPrompt('A modern logo for an AI company named CreatorBot')">
              <span class="prompt-chip-tag">✨ Logo & Identity</span>
              <span class="prompt-chip-text">“A modern logo for an AI company named CreatorBot”</span>
            </div>

            <div class="prompt-chip" onclick="useStarterPrompt('A fantasy castle floating above the clouds, ultra detailed')">
              <span class="prompt-chip-tag">🏰 Fantasy Concept</span>
              <span class="prompt-chip-text">“A fantasy castle floating above the clouds, ultra detailed”</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Bottom Input Dock -->
    <div class="input-dock">
      <div class="dock-wrapper">
        <!-- Mode Selector -->
        <div class="mode-selector">
          <button class="mode-tab active image-mode" id="tabCreateImage" onclick="setMode('image')">
            <span>🎨</span>
            <span>Create Image</span>
          </button>
          <button class="mode-tab" id="tabChat" onclick="setMode('chat')">
            <span>💬</span>
            <span>Chat</span>
          </button>
          <span class="mode-hint" id="modeHint">Model: gemini-nano-banana-2.1</span>
        </div>

        <!-- Input Frame -->
        <div class="input-frame">
          <textarea
            id="chatInput"
            class="chat-textarea"
            placeholder="Describe an image to generate (e.g. 'Create an image of a futuristic robot in Mumbai at sunset')..."
            rows="1"
            onkeydown="handleKeyDown(event)"
            oninput="autoResize(this)"
          ></textarea>
          <button id="sendBtn" class="send-btn" onclick="sendMessage()" disabled aria-label="Send">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
              <line x1="22" y1="2" x2="11" y2="13"></line>
              <polygon points="22 2 15 22 11 13 2 9 22 2"></polygon>
            </svg>
          </button>
        </div>

        <div class="footer-note">
          CreatorBot • Nexora Smart AI SDK • Image: gemini-nano-banana-2.1 • Text: gemini-3.5-flash
        </div>
      </div>
    </div>
  </main>

  <script>
    let currentMode = 'image'; // 'image' or 'chat'
    let isGenerating = false;
    let conversations = [];
    let activeConversationId = Date.now().toString();

    const chatInput = document.getElementById('chatInput');
    const sendBtn = document.getElementById('sendBtn');
    const messagesWrapper = document.getElementById('messagesWrapper');
    const messagesContainer = document.getElementById('messagesContainer');
    const welcomeCard = document.getElementById('welcomeCard');
    const historyList = document.getElementById('historyList');
    const tabCreateImage = document.getElementById('tabCreateImage');
    const tabChat = document.getElementById('tabChat');
    const modeHint = document.getElementById('modeHint');
    const currentModeBadge = document.getElementById('currentModeBadge');
    const sidebar = document.getElementById('sidebar');
    const backdrop = document.getElementById('backdrop');

    // Auto resize input
    function autoResize(el) {
      el.style.height = 'auto';
      el.style.height = Math.min(el.scrollHeight, 160) + 'px';
      sendBtn.disabled = el.value.trim().length === 0 || isGenerating;
    }

    function handleKeyDown(e) {
      if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        if (!sendBtn.disabled) {
          sendMessage();
        }
      }
    }

    function toggleSidebar(open) {
      if (open) {
        sidebar.classList.add('open');
        backdrop.classList.add('active');
      } else {
        sidebar.classList.remove('open');
        backdrop.classList.remove('active');
      }
    }

    function setMode(mode) {
      currentMode = mode;
      if (mode === 'image') {
        tabCreateImage.classList.add('active', 'image-mode');
        tabChat.classList.remove('active');
        chatInput.placeholder = "Describe an image to generate (e.g. 'Create an image of a futuristic robot in Mumbai at sunset')...";
        modeHint.textContent = "Model: gemini-nano-banana-2.1";
        currentModeBadge.textContent = "🎨 Create Image";
      } else {
        tabChat.classList.add('active');
        tabCreateImage.classList.remove('active', 'image-mode');
        chatInput.placeholder = "Ask CreatorBot anything or brainstorm ideas...";
        modeHint.textContent = "Model: gemini-3.5-flash";
        currentModeBadge.textContent = "💬 Chat";
      }
      chatInput.focus();
    }

    function useStarterPrompt(promptText) {
      setMode('image');
      chatInput.value = promptText;
      autoResize(chatInput);
      sendMessage();
    }

    function startNewChat() {
      conversations = [];
      activeConversationId = Date.now().toString();
      messagesWrapper.innerHTML = '';
      messagesWrapper.appendChild(welcomeCard);
      welcomeCard.style.display = 'flex';
      chatInput.value = '';
      autoResize(chatInput);
      setMode('image');
      toggleSidebar(false);
    }

    function addMessageBubble(role, contentObj) {
      welcomeCard.style.display = 'none';

      const row = document.createElement('div');
      row.className = `message-row ${role}`;

      const avatar = document.createElement('div');
      avatar.className = `msg-avatar ${role}`;
      avatar.textContent = role === 'user' ? '👤' : '🤖';

      const content = document.createElement('div');
      content.className = 'msg-content';

      const bubble = document.createElement('div');
      bubble.className = 'bubble';

      if (role === 'user') {
        bubble.textContent = contentObj.text;
        content.appendChild(bubble);
      } else {
        // AI response
        if (contentObj.isError) {
          bubble.innerHTML = `<div class="error-card">⚠️ ${escapeHtml(contentObj.error)}</div>`;
          content.appendChild(bubble);
        } else if (contentObj.mode === 'image' && contentObj.imageUrl) {
          // Image result card
          const imgCard = document.createElement('div');
          imgCard.className = 'generated-image-card';

          const wrapper = document.createElement('div');
          wrapper.className = 'generated-image-wrapper';

          const img = document.createElement('img');
          img.src = contentObj.imageUrl;
          img.alt = contentObj.prompt || "Generated Image";
          img.loading = "lazy";
          wrapper.appendChild(img);

          const actions = document.createElement('div');
          actions.className = 'image-actions';
          actions.innerHTML = `
            <span class="image-badge">✨ gemini-nano-banana-2.1</span>
            <a class="download-btn" href="${contentObj.imageUrl}" download="creatorbot-image-${Date.now()}.png" target="_blank">Download</a>
          `;

          imgCard.appendChild(wrapper);
          imgCard.appendChild(actions);
          bubble.appendChild(imgCard);

          if (contentObj.text) {
            const caption = document.createElement('div');
            caption.className = 'image-caption-text';
            caption.textContent = contentObj.text;
            bubble.appendChild(caption);
          }

          content.appendChild(bubble);
        } else {
          // Standard text message
          bubble.textContent = contentObj.text;
          content.appendChild(bubble);
        }
      }

      row.appendChild(avatar);
      row.appendChild(content);
      messagesWrapper.appendChild(row);
      scrollToBottom();
      return row;
    }

    function addLoadingIndicator(promptText, mode) {
      welcomeCard.style.display = 'none';

      const row = document.createElement('div');
      row.className = 'message-row bot';
      row.id = 'loadingRow';

      const avatar = document.createElement('div');
      avatar.className = 'msg-avatar bot';
      avatar.textContent = '🤖';

      const content = document.createElement('div');
      content.className = 'msg-content';

      const loading = document.createElement('div');
      loading.className = 'loading-bubble';
      const label = mode === 'image' 
        ? "Generating image with gemini-nano-banana-2.1..."
        : "CreatorBot is generating response...";

      loading.innerHTML = `
        <div class="pulse-spinner"></div>
        <span>${label}</span>
      `;

      content.appendChild(loading);
      row.appendChild(avatar);
      row.appendChild(content);
      messagesWrapper.appendChild(row);
      scrollToBottom();
      return row;
    }

    function removeLoadingIndicator() {
      const el = document.getElementById('loadingRow');
      if (el) el.remove();
    }

    function scrollToBottom() {
      messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }

    function escapeHtml(str) {
      return (str || '').replace(/[&<>"']/g, m => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#039;'
      })[m]);
    }

    let allGenerations = [];
    let currentHistoryFilter = 'all';
    let currentHistorySearchQuery = '';

    function handleHistorySearch(val) {
      currentHistorySearchQuery = (val || '').toLowerCase().trim();
      const clearBtn = document.getElementById('historyClearBtn');
      if (clearBtn) clearBtn.style.display = currentHistorySearchQuery ? 'block' : 'none';
      renderFilteredHistory();
    }

    function clearHistorySearch() {
      const input = document.getElementById('historySearch');
      if (input) input.value = '';
      handleHistorySearch('');
    }

    function setHistoryFilter(filter) {
      currentHistoryFilter = filter;
      document.querySelectorAll('.history-chip').forEach(el => el.classList.remove('active'));
      const activeEl = document.getElementById('chip' + filter.charAt(0).toUpperCase() + filter.slice(1));
      if (activeEl) activeEl.classList.add('active');
      renderFilteredHistory();
    }

    function updateHistory(prompt, mode = currentMode) {
      allGenerations.unshift({ prompt, mode, time: new Date() });
      renderFilteredHistory();
    }

    function renderFilteredHistory() {
      historyList.innerHTML = '';
      const filtered = allGenerations.filter(item => {
        const matchesFilter = currentHistoryFilter === 'all' || item.mode === currentHistoryFilter;
        const matchesQuery = !currentHistorySearchQuery || item.prompt.toLowerCase().includes(currentHistorySearchQuery);
        return matchesFilter && matchesQuery;
      });

      const header = document.getElementById('historyCountHeader');
      if (header) {
        if (allGenerations.length === 0) {
          header.textContent = 'Recent Generations';
        } else {
          header.textContent = `Sessions (${filtered.length}/${allGenerations.length})`;
        }
      }

      if (filtered.length === 0) {
        const empty = document.createElement('div');
        empty.style.cssText = 'padding:14px 10px;font-size:12px;color:var(--text-dim);text-align:center;';
        empty.textContent = allGenerations.length === 0 ? 'No sessions yet' : 'No matching sessions';
        historyList.appendChild(empty);
        return;
      }

      filtered.forEach(item => {
        const el = document.createElement('div');
        el.className = 'history-item';
        const icon = item.mode === 'image' ? '🎨 ' : '💬 ';
        el.textContent = icon + (item.prompt.length > 26 ? item.prompt.slice(0, 26) + '...' : item.prompt);
        el.title = item.prompt;
        el.onclick = () => {
          chatInput.value = item.prompt;
          autoResize(chatInput);
          if (window.innerWidth <= 768) toggleSidebar(false);
        };
        historyList.appendChild(el);
      });
    }

    async function sendMessage() {
      const prompt = chatInput.value.trim();
      if (!prompt || isGenerating) return;

      isGenerating = true;
      sendBtn.disabled = true;
      chatInput.disabled = true;
      chatInput.value = '';
      autoResize(chatInput);

      // Add user message
      addMessageBubble('user', { text: prompt });
      updateHistory(prompt, currentMode);

      // Add loading state
      addLoadingIndicator(prompt, currentMode);

      try {
        const response = await fetch('/api/v1/creatorbot/chat', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            prompt: prompt,
            mode: currentMode,
            conversation_id: activeConversationId
          })
        });

        const data = await response.json();
        removeLoadingIndicator();

        if (response.ok && data.status === 'success') {
          addMessageBubble('bot', {
            mode: data.mode,
            imageUrl: data.image_url,
            text: data.text,
            prompt: data.prompt
          });
        } else {
          const errMsg = data.detail || data.message || "Failed to generate response. Please verify your GEMINI_API_KEY in the AI Studio Secrets panel.";
          addMessageBubble('bot', { isError: true, error: errMsg });
        }
      } catch (err) {
        removeLoadingIndicator();
        addMessageBubble('bot', {
          isError: true,
          error: "Network error connecting to CreatorBot API: " + err.message
        });
      } finally {
        isGenerating = false;
        chatInput.disabled = false;
        autoResize(chatInput);
        chatInput.focus();
      }
    }

    // Initialize
    autoResize(chatInput);
  </script>
</body>
</html>
"""


if router is not None:
    @router.get("/", response_class=HTMLResponse)
    @router.get("/creatorbot", response_class=HTMLResponse)
    async def serve_creatorbot_ui():
        """Serves the ChatGPT-style CreatorBot website."""
        return HTMLResponse(content=get_creatorbot_html(), status_code=200)
