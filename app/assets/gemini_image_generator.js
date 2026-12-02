import { GoogleGenAI } from "@google/genai";

const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY });

async function generateImage(prompt) {
  const response = await ai.models.generateContent({
    model: "gemini-nano-banana-2.1",
    contents: prompt,
    config: {
      responseModalities: ["TEXT", "IMAGE"],
      responseFormat: {
        image: {
          aspectRatio: "1:1",
          imageSize: "1K"
        }
      }
    }
  });

  for (const part of response.candidates[0].content.parts) {
    if (part.inlineData) {
      return `data:${part.inlineData.mimeType};base64,${part.inlineData.data}`;
    }
  }

  throw new Error("No image was returned.");
}

async function handleMessage(userMessage) {
  const imageWords = ["photo", "image", "picture", "poster", "logo", "wallpaper"];

  const wantsImage = imageWords.some(word =>
    userMessage.toLowerCase().includes(word)
  );

  if (wantsImage) {
    const imageUrl = await generateImage(userMessage);
    return { type: "image", imageUrl };
  }

  // Otherwise, use your normal Gemini chat model
  return { type: "text", text: await generateChatReply(userMessage) };
}

export { generateImage, handleMessage };
