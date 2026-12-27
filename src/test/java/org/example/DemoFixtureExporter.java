package org.example;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.service.*;
import java.nio.file.*;
public class DemoFixtureExporter {
    public static void main(String[] args) throws Exception {
        var mapper=new ObjectMapper().findAndRegisterModules();
        mapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        Files.writeString(Path.of("src/main/resources/static/demo-scenarios.json"),mapper.writerWithDefaultPrettyPrinter().writeValueAsString(new ScenarioService(new RiskEngine()).scenarios())+"\n");
    }
}
