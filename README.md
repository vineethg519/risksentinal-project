https://medium.com/@vineethga94/beyond-the-dashboard-building-agentic-sentinels-to-solve-silent-data-drift-6d36395210f8 

Project flow (Steps):
1.	**Ingestion**: The Account Service (Java) fetches or generates the synthetic data.
2.	**Request**: The AI Gateway (Java/Spring AI) packages this data into a JSON payload and calls the LangGraph Agent (deployed as a Python microservice).
3.	**Analysis**: The LangGraph Orchestrator creates a state object and triggers its internal multi-agent loop:
     **Analyzer Agent**: Looks at transaction trends.
     **Predictor Agent**: Calculates the probability of failure based on the deposit schedule.
     **Strategy Agent**: Generates a mitigation plan (e.g., recommend a 3-day payment delay).
5.	**Response**: The completed state is returned to Spring Boot as a structured response.
6.	**Execution**: Spring Boot takes action (e.g., updates a loan status flag).
