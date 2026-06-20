# NutriMate 🎯

## Problem Statement

People struggle to track their nutrition effectively and adjusting it for their personal goals, especially when eating at restaurants / ordering food. The challenge is multi-faceted:

- **Complexity**: Restaurant menus contain dozens of items with unclear nutritional values and from many sources: Websites, menus, pdfs etc.
- **Decision fatigue**: Users must manually look up every menu item and calculate everything themselves
- **Reluctance**: Users are reluctant to eat at restaurants / order food since they can't easily track their macros
- **Lifestyle**: Ordering food is mostly considered an unhealthy lifestyle & slows fitness goals

## Vision

**NutriMate is a personal AI fitness assistant that makes nutrition tracking effortless and intelligent, while also providing guidance for the user to achieve it's personal fitness goals**

We envision an app where users can naturally converse with their AI Fitness Coach about food choices, receive personalized guidance based on their fitness goals, and make healthier decisions without the mental overhead of manual tracking.

---

## MVP Core Feature: AI Nutrition Chat & Tracking

### What It Is
A conversational AI interface that understands restaurant food in natural language logs calories, analyzes macronutrient intake, and provides real-time guidance.

### Key User Flows

#### 1. Natural Language Meal Logging
```
User: "I just ate 8 strips KFC menu with diet coke and large fries"
AI Coach: "Logged for you: ✓ KFC 8-pc fried chicken (960 kcal, 42g protein), Diet Coke (5 kcal), Large fries (365 kcal) | Total: 1,330 kcal. You are 90% away of hitting your protein goals for today while being 10% under recommended calories for muscle gain"
```

#### 2. Goal Progress Tracking
```
User: "How many proteins do I need to hit my goal for today?"
AI Coach: "Your daily protein target is 175g. You've consumed 42g so far — you need 133g more. Let me check what's available..."
```

#### 3. Intelligent Meal Recommendations
```
User: "What do you recommend for me to order to hit my macronutrients goals today?"
AI Coach: "Based on your remaining needs, You can choose to order anything from the following custom menu:
    - Grilled salmon from Atlantic Fish (420 kcal, 45g protein) ⭐
    - Quinoa salad from Organic Garden (380 kcal, 18g protein)
   This will put you at ~95% of your daily protein goal with moderate calories."
```

---

## MVP Features Breakdown

| Feature | Description | Priority |
|---------|------------|----------|
| **AI Chat Interface** | Conversational interface for nutrition queries and logging | 🔴 P0 |
| **Natural Language Meal Logging** | Parse meal descriptions from restaurants in DB | 🔴 P0 |
| **Macronutrient Analysis** | Calculate proteins, carbs, fats vs user goals | 🔴 P0 |
| **Smart Recommendations** | Suggest meals to hit daily targets | 🟡 P1 |
| **Multi-Restaurant Aggregation** | Query all restaurants in the database for recommendations | 🟡 P1 |
| **PDF Menu Extraction Tool** | LLM-based menu digitization pipeline | 🟢 P2 |
| **User Profile Management** | Store fitness goals, preferences, dietary restrictions | 🟡 P1 |

---

## Technical Architecture Overview

### Core Components

1. **Chat Service (LLM Orchestrator)**
   - Natural language understanding layer
   - Routes queries to appropriate tools
   - Generates conversational responses

2. **Restaurant API (Backend Tool Layer)**
   - SQL database queries executed via REST endpoints
   - Handles restaurant/menu data operations
   - Exposed as callable services for the LLM

3. **PDF Menu Extraction Pipeline**
   - Ingests digital menu PDFs
   - A vision LLM reads the PDF natively and extracts items with nutritional data
   - Populates the database automatically

### Technology Stack

- **Backend**: Spring Boot (Kotlin)
- **AI Framework**: LangChain4j + OpenAI API
- **Database**: PostgreSQL
- **PDF Processing**: Vision LLM reading the PDF natively (no OCR / text extraction)

---

## Roadmap

### Phase 1: MVP (Current Sprint) ✅
- [x] Define core architecture (Chat Service → Tools pattern)
- [ ] Build PDF Menu Extraction tool
- [ ] Implement chat service that routes to tools
- [ ] Create meal logging feature via natural language
- [ ] Add macronutrient tracking and goal analysis

### Phase 2: User Context & Personalization 🚧
- [ ] User profile management (goals, preferences, dietary restrictions)
- [ ] Meal history timeline with insights
- [ ] Daily/weekly progress dashboards
- [ ] Adaptive recommendations based on user data

### Phase 3: Enhanced Intelligence 🔮
- [ ] Recipe builder from menu items
- [ ] Food swaps for meal planning
- [ ] Integration with wearable data (fitness tracking)
- [ ] Image-based food recognition (camera → nutrition log)

---

## Success Metrics (MVP)

1. **Logging Speed**: Users can log meals in < 5 seconds via chat (vs ~30s manually)
2. **Accuracy**: 90%+ meal parsing accuracy for restaurant items
3. **Goal Relevance**: Recommendations hit user macronutrient targets within ±10%

---

## Open Questions / Decisions to Make

- Should the chat interface be built on top of existing frameworks or custom UI?
- How do we handle ambiguous user inputs (e.g., "I had chicken" without specifying restaurant)?
- What format will PDF menu extraction output? (Structured JSON schema for ingestion)
