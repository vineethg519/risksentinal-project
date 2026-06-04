import asyncio
import httpx
from typing import TypedDict
from langgraph.graph import StateGraph, END
from langchain_ollama import ChatOllama

# --- STEP 1: Define the Shared Whiteboard (State) ---
class SentinelState(TypedDict):
    raw_data: dict
    analysis: str

# --- STEP 2: The Nodes (The Workers) ---

# Node A: Fetch data from your Spring Boot app
async def ingest_node(state: SentinelState):
    print("\n[Node: Ingest] 📥 Fetching data from Java backend...")
    url = "http://localhost:8080/api/v1/sentinel/risk-snapshot"
    async with httpx.AsyncClient() as client:
        response = await client.get(url)
        return {"raw_data": response.json()}

# Node B: Use Ollama to reason about the data
async def analyze_node(state: SentinelState):
    print("[Node: Analyze] 🧠 AI is reasoning about the risk...")

    # Initialize your local model (Ensure Ollama is running on your Mac!)
    llm = ChatOllama(model="llama3.2", temperature=0)

    data = state["raw_data"]
    prompt = f"""
    As a banking risk officer, evaluate this account:
    - Current Balance: ${data['account']['currentBalance']}
    - Payment Due: ${data['obligation']['amount']}
    - Payment Date: {data['obligation']['dueDayOfMonth']}th of the month
    - Next Payday: {data['account']['nextPayday']}
    
    Evaluate if the balance covers the payment or if the payday arrives too late.
    Provide a concise risk assessment.
    """

    response = await llm.ainvoke(prompt)
    return {"analysis": response.content}

# --- STEP 3: Build the Graph ---
workflow = StateGraph(SentinelState)

workflow.add_node("ingest", ingest_node)
workflow.add_node("analyze", analyze_node)

# Flow: Start -> Ingest -> Analyze -> End
workflow.set_entry_point("ingest")
workflow.add_edge("ingest", "analyze")
workflow.add_edge("analyze", END)

app = workflow.compile()

# --- STEP 4: Execution ---
async def main():
    print("🚀 Starting Auto-Pay Risk Sentinel...")
    final_output = await app.ainvoke({"raw_data": {}, "analysis": ""})

    print("\n--- FINAL RISK ASSESSMENT ---")
    print(final_output["analysis"])

if __name__ == "__main__":
    asyncio.run(main())