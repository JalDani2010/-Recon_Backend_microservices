package com.tekion.recon.approval.service;

import com.tekion.recon.approval.dto.AiRecommendationResponse;
import com.tekion.recon.approval.model.Approval;
import com.tekion.recon.shared.enums.ApprovalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiRecommendationServiceTest {

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private WebClient webClient;

    @InjectMocks
    private AiRecommendationService aiRecommendationService;

    private Approval approval;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(aiRecommendationService, "aiServiceUrl", "http://localhost:8084");
        
        approval = Approval.builder()
            .id(1L)
            .vehicleId(100L)
            .vin("VIN123456")
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Repair Estimate")
            .description("Engine repair")
            .requestedAmount(2500.0)
            .build();
    }

    @Test
    void testGetRecommendation_Success() {
        // Arrange
        AiRecommendationResponse mockResponse = AiRecommendationResponse.builder()
            .recommendation("APPROVE")
            .confidenceScore(0.85)
            .reasoning("Repair cost within acceptable range")
            .build();

        WebClient.RequestBodyUriSpec requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
        WebClient.RequestBodySpec requestBodySpec = mock(WebClient.RequestBodySpec.class);
        WebClient.RequestHeadersSpec requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(AiRecommendationResponse.class))
            .thenReturn(Mono.just(mockResponse));

        // Act
        AiRecommendationResponse result = aiRecommendationService.getRecommendation(approval);

        // Assert
        assertNotNull(result);
        assertEquals("APPROVE", result.getRecommendation());
        assertEquals(0.85, result.getConfidenceScore());
        assertEquals("Repair cost within acceptable range", result.getReasoning());
    }

    @Test
    void testGetRecommendation_FallbackToRuleBasedHighAmount() {
        // Arrange - High repair amount should trigger fallback
        approval.setRequestedAmount(6000.0);
        approval.setType(ApprovalType.REPAIR_ESTIMATE);

        WebClient.RequestBodyUriSpec requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
        WebClient.RequestBodySpec requestBodySpec = mock(WebClient.RequestBodySpec.class);
        WebClient.RequestHeadersSpec requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(AiRecommendationResponse.class))
            .thenThrow(new RuntimeException("AI Service unavailable"));

        // Act
        AiRecommendationResponse result = aiRecommendationService.getRecommendation(approval);

        // Assert - Should fallback to rule-based logic
        assertNotNull(result);
        assertEquals("REJECT", result.getRecommendation());
        assertEquals(0.85, result.getConfidenceScore());
        assertTrue(result.getReasoning().contains("$5000"));
    }

    @Test
    void testGetRecommendation_RuleBasedLowVendorSelection() {
        // Arrange
        approval.setRequestedAmount(500.0);
        approval.setType(ApprovalType.VENDOR_SELECTION);

        WebClient.RequestBodyUriSpec requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
        WebClient.RequestBodySpec requestBodySpec = mock(WebClient.RequestBodySpec.class);
        WebClient.RequestHeadersSpec requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(AiRecommendationResponse.class))
            .thenThrow(new RuntimeException("AI Service unavailable"));

        // Act
        AiRecommendationResponse result = aiRecommendationService.getRecommendation(approval);

        // Assert
        assertNotNull(result);
        assertEquals("APPROVE", result.getRecommendation());
        assertEquals(0.90, result.getConfidenceScore());
    }

    @Test
    void testGetRecommendation_RuleBasedPriceAdjustment() {
        // Arrange
        approval.setRequestedAmount(300.0);
        approval.setType(ApprovalType.PRICE_ADJUSTMENT);

        WebClient.RequestBodyUriSpec requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
        WebClient.RequestBodySpec requestBodySpec = mock(WebClient.RequestBodySpec.class);
        WebClient.RequestHeadersSpec requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(AiRecommendationResponse.class))
            .thenThrow(new RuntimeException("AI Service unavailable"));

        // Act
        AiRecommendationResponse result = aiRecommendationService.getRecommendation(approval);

        // Assert
        assertNotNull(result);
        assertEquals("APPROVE", result.getRecommendation());
        assertEquals(0.95, result.getConfidenceScore());
    }
}

