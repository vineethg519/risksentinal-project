package org.example;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.service.ScenarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class RiskApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired ScenarioService scenarios;
    private Map<String,Object> valid() {
        return mapper.convertValue(scenarios.scenarios().getFirst().input(),new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){});
    }
    private void invalid(Map<String,Object> data) throws Exception {
        mvc.perform(post("/api/v1/sentinel/assess").contentType("application/json").content(mapper.writeValueAsBytes(data)))
            .andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }
    @Test void servesScenariosAndStructuredAssessment() throws Exception {
        mvc.perform(get("/api/v1/sentinel/scenarios")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(6));
        mvc.perform(post("/api/v1/sentinel/assess").contentType("application/json").content(mapper.writeValueAsBytes(valid())))
            .andExpect(status().isOk()).andExpect(jsonPath("$.severity").value("HIGH")).andExpect(jsonPath("$.shortfall").value(350)).andExpect(jsonPath("$.trace.length()").value(4));
    }
    @Test void rejectsMissingNegativeOversizedAndFractionalMoney() throws Exception {
        var data=valid();data.remove("paymentAmount");invalid(data);
        for(Object value: new Object[]{-1,10000001,1.001,"NaN"}) {data=valid();data.put("currentBalance",value);invalid(data);}
        data=valid();data.put("ownerName","a".repeat(81));invalid(data);
        data=valid();data.put("depositHistory",java.util.List.of(100,200));invalid(data);
        data=valid();data.put("depositHistory",java.util.Arrays.asList(100,null,200));invalid(data);
        data=valid();data.put("depositHistory",java.util.List.of(0,100,200));invalid(data);
    }
    @Test void rejectsPastOutOfRangeAndMalformedDates() throws Exception {
        for(String value: new String[]{"2026-12-26","2028-01-01","2026-02-30","invalid"}) {var data=valid();data.put("paymentDate",value);invalid(data);}
    }
    @Test void rejectsUnknownFieldsAndMalformedJson() throws Exception {
        var data=valid();data.put("executePayment",true);invalid(data);
        mvc.perform(post("/api/v1/sentinel/assess").contentType("application/json").content("{"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Malformed JSON or invalid field type."));
    }
    @Test void boundsJsonRequestBodies() throws Exception {
        mvc.perform(post("/api/v1/sentinel/assess").contentType("application/json").content(" ".repeat(32769)))
            .andExpect(status().isPayloadTooLarge()).andExpect(jsonPath("$.status").value(413));
    }
    @Test void servesUiHealthAndSecurityHeaders() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(header().string("X-Content-Type-Options","nosniff")).andExpect(header().exists("Content-Security-Policy"));
        mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/api/v1/sentinel/risk-snapshot")).andExpect(status().isOk()).andExpect(jsonPath("$.synthetic").value(true));
    }
    @Test void staticShowcaseMatchesCurrentJavaEngine() throws Exception {
        var expected=mapper.readTree(mapper.writeValueAsString(scenarios.scenarios()));
        var fixture=mapper.readTree(Files.readString(Path.of("src/main/resources/static/demo-scenarios.json")));
        assertEquals(expected,fixture,"Regenerate with ./gradlew exportDemo after policy changes.");
    }
}
