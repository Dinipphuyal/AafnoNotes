# AI Chat Feature - Complete Guide

## Overview

Your app now includes an AI-powered chat assistant using **Google Gemini Flash 2.0**! Users can ask questions, get answers, and export conversations to PDF.

---

## Features

### ✨ What's New:

1. **AI Chat Interface**
   - Chat with Gemini AI
   - Real-time responses
   - Beautiful chat bubbles
   - Markdown rendering (bold, italic, lists, etc.)

2. **Markdown Support**
   - **Bold text** renders properly
   - *Italic text* displays correctly
   - Lists and formatting preserved
   - Code blocks supported

3. **Export to PDF**
   - Save entire conversation as PDF
   - Organized by folders
   - Saved to Downloads/AfnoNote/
   - Easy to share and reference

4. **Smart Text Rendering**
   - AI responses use Markwon library
   - Proper formatting for technical content
   - Line spacing for readability
   - Color-coded messages (user vs AI)

---

## How to Use

### Step 1: Get Gemini API Key (FREE)

1. Visit: https://makersuite.google.com/app/apikey
2. Sign in with Google account
3. Click "Create API Key"
4. Copy your API key

**Note**: Gemini API is FREE with generous limits!

### Step 2: First Time Setup

1. Open the app
2. Tap "AI Chat" in bottom navigation
3. Dialog appears asking for API key
4. Paste your API key
5. Tap "Save"

**Your API key is saved locally and never shared!**

### Step 3: Chat with AI

1. Type your question in the input field
2. Tap send button (paper plane icon)
3. Wait for AI response (progress indicator shows)
4. Continue conversation naturally

### Step 4: Export to PDF

1. Tap the save icon (top-right)
2. Select or create a folder
3. Name your PDF (default: AI_Chat_[timestamp])
4. Tap "Create"
5. PDF saved to Downloads/AfnoNote/[FolderName]

---

## Example Conversations

### Study Help:
```
You: Explain photosynthesis in simple terms

AI: **Photosynthesis** is the process plants use to make food:

1. **Light Absorption**: Chlorophyll captures sunlight
2. **Water + CO2**: Plants take in water and carbon dioxide
3. **Glucose Production**: Creates sugar (food) for the plant
4. **Oxygen Release**: Releases oxygen as a byproduct

*Formula*: 6CO2 + 6H2O + Light → C6H12O6 + 6O2
```

### Homework Help:
```
You: How do I solve quadratic equations?

AI: There are **three main methods**:

**1. Factoring**
- Factor the equation into (x + a)(x + b) = 0
- Solve for x

**2. Quadratic Formula**
- x = (-b ± √(b² - 4ac)) / 2a
- Works for all quadratic equations

**3. Completing the Square**
- Rearrange to perfect square form
- Take square root of both sides
```

### General Knowledge:
```
You: What are the planets in our solar system?

AI: The **8 planets** in order from the Sun:

1. **Mercury** - Smallest, closest to Sun
2. **Venus** - Hottest planet
3. **Earth** - Our home
4. **Mars** - The Red Planet
5. **Jupiter** - Largest planet
6. **Saturn** - Famous rings
7. **Uranus** - Tilted rotation
8. **Neptune** - Farthest from Sun

*Fun fact*: Pluto is now classified as a dwarf planet!
```

---

## UI Design

### Chat Bubbles:

**User Messages** (Right side):
- Cyan background
- White text
- Rounded corners
- Aligned to right

**AI Messages** (Left side):
- Dark background
- White text with "AI Assistant" label
- Purple accent for label
- Markdown formatting
- Aligned to left

### Input Area:
- Material Design text field
- Multi-line support (up to 4 lines)
- Send button with gradient
- Smooth animations

### Toolbar:
- Back button (left)
- "AI Assistant" title (center)
- Export PDF button (right)

---

## Markdown Rendering

The AI responses support full markdown:

| Markdown | Renders As |
|----------|------------|
| `**bold**` | **bold** |
| `*italic*` | *italic* |
| `# Heading` | Large heading |
| `- List item` | • List item |
| `` `code` `` | `code` |
| `> Quote` | Quoted text |

---

## PDF Export Format

### Structure:
```
AI Chat Conversation
==================================================

You:
[Your message]

--------------------------------------------------

AI Assistant:
[AI response with formatting]

--------------------------------------------------

You:
[Next message]

...
```

### Features:
- Clean text format
- Clear separation between messages
- Labels for user vs AI
- Preserves conversation flow
- Easy to read and print

---

## Technical Details

### API Used:
- **Model**: Gemini 2.0 Flash Experimental
- **Provider**: Google AI
- **Cost**: FREE (with limits)
- **Speed**: Very fast responses
- **Quality**: High-quality, accurate answers

### Libraries:
- `generativeai:0.1.2` - Gemini SDK
- `markwon:4.6.2` - Markdown rendering
- Kotlin Coroutines - Async operations

### Storage:
- API key: SharedPreferences (local only)
- Chat history: In-memory (not saved)
- Exported PDFs: Downloads/AfnoNote/

---

## Tips for Best Results

### 1. Be Specific
❌ "Tell me about science"
✅ "Explain Newton's three laws of motion"

### 2. Ask Follow-up Questions
```
You: What is machine learning?
AI: [Explains ML]
You: Can you give me a simple example?
AI: [Provides example]
```

### 3. Request Formatting
```
You: List the steps to solve this problem
AI: [Provides numbered list]

You: Explain this with examples
AI: [Includes examples]
```

### 4. Use for Various Topics
- Homework help
- Study notes
- General knowledge
- Explanations
- Summaries
- Problem solving

---

## Troubleshooting

### "Error initializing AI"
- Check your API key is correct
- Verify internet connection
- Try re-entering API key

### "Failed to generate response"
- Check internet connection
- API key might be invalid
- Try again in a moment

### "No conversation to export"
- You need at least one message exchange
- Send a message first, then export

### PDF export fails
- Check storage permission
- Ensure enough storage space
- Try a different folder name

---

## Privacy & Security

### Your Data:
✅ API key stored locally only
✅ Conversations not saved automatically
✅ No data sent to third parties
✅ Export only when you choose

### API Key Safety:
- Never share your API key
- Stored securely on device
- Can be changed anytime
- Only used for Gemini API calls

---

## Future Enhancements (Ideas)

- Save chat history
- Voice input
- Image analysis
- Multiple conversations
- Chat templates
- Export to other formats

---

## Getting Started Checklist

- [ ] Get Gemini API key from Google
- [ ] Open AI Chat in app
- [ ] Enter API key
- [ ] Send first message
- [ ] Try markdown formatting
- [ ] Export conversation to PDF
- [ ] Share with friends!

---

## Support

### Need Help?
- Check API key is correct
- Ensure internet connection
- Verify storage permissions
- Try restarting the app

### Get API Key:
🔗 https://makersuite.google.com/app/apikey

### Learn More About Gemini:
🔗 https://ai.google.dev/

---

Enjoy chatting with AI! 🤖✨
