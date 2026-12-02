"""
NEXORA Core AI Chatbot Backend Entrypoint
Run with:
    uvicorn main:app --host 0.0.0.0 --port 8000 --reload
"""

import sys
import os

# Ensure current directory is on python path
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from app.main import app, create_app

if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
