# Risk Sentinel: Agentic AI for Silent Data Drift

[![Medium Article](https://img.shields.io/badge/Medium-Read_Article-black?style=flat&logo=medium)](https://medium.com/@vineethga94/beyond-the-dashboard-building-agentic-sentinels-to-solve-silent-data-drift-6d36395210f8)

Risk Sentinel is an Agentic AI solution designed to move beyond traditional static dashboards. It builds "Agentic Sentinels" that proactively monitor, analyze, and mitigate silent data drift in transaction and loan environments before they impact business outcomes. 

![Risk Sentinel Architecture](architecture.png) 

## 🔄 Architecture & Project Flow

The system operates across a Java/Spring Boot backend and a Python LangGraph microservice.

1. **Ingestion:** The Account Service (Java) fetches or generates synthetic transaction data.
2. **Request:** The AI Gateway (Java/Spring AI) packages this data into a JSON payload and calls the LangGraph Agent (deployed as a Python microservice).
3. **Analysis:** The LangGraph Orchestrator creates a state object and triggers its internal multi-agent loop:
   - 🔍 **Analyzer Agent:** Looks at transaction trends and identifies drift.
   - 📈 **Predictor Agent:** Calculates the probability of failure based on the deposit schedule.
   - 🛡️ **Strategy Agent:** Generates a mitigation plan (e.g., recommending a 3-day payment delay).
4. **Response:** The completed state is returned to Spring Boot as a structured response.
5. **Execution:** Spring Boot takes automated action (e.g., updates a loan status flag) based on the AI Strategy Agent's recommendation.

---

## 🛠️ Prerequisites

Before you begin, ensure you have the following installed on your machine:
- **Java 21** (or compatible version)
- **Maven** or **Gradle** (depending on your Spring Boot setup)
- **Python 3.10+**
- **Ollama** (for running local LLMs)
- An IDE of your choice (IntelliJ IDEA, VS Code, Eclipse, etc.)

---

## 🚀 Local Setup Instructions

Follow these steps to run Risk Sentinel locally.

### 1. Start the Spring Boot Application
Open the Spring Boot project in your IDE and run the main application class. Ensure it successfully binds to its designated port (default is usually `8080`).

### 2. Start the Local LLM via Ollama
Open a terminal window to verify and run your local model.
```bash
# List the current Ollama LLMs installed on your system
ollama list

# Run the Llama 3.2 model (or your preferred model)
ollama run llama3.2
```

### 3. Start the LangGraph Python Microservice
Open a *new* terminal window at the root of the Spring Boot application (or wherever the Python `ai_brain` directory is located).

```bash
# Activate the Python virtual environment
source venv/bin/activate 

# Install required dependencies
pip3 install httpx     

# Run the Sentinel Brain script
python3 ai_brain/sentinel_brain.py
```

---

## 📖 Further Reading
For a deep dive into the philosophy, architecture, and code behind this project, check out my full write-up on Medium: 
[Beyond the Dashboard: Building Agentic Sentinels to Solve Silent Data Drift](https://medium.com/@vineethga94/beyond-the-dashboard-building-agentic-sentinels-to-solve-silent-data-drift-6d36395210f8).
