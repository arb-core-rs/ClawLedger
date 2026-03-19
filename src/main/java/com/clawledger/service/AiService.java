package com.clawledger.service;

import com.clawledger.domain.AiRequest;
import com.clawledger.repository.AiRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AiService {
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(\\d+(?:\\.\\d{1,2})?)");
    private final AiRequestRepository aiRequestRepository;
    private final ReportService reportService;

    public AiService(AiRequestRepository aiRequestRepository, ReportService reportService) {
        this.aiRequestRepository = aiRequestRepository;
        this.reportService = reportService;
    }

    @Transactional
    public Map<String, Object> parseBooking(UUID userId, UUID ledgerId, String text) {
        Matcher matcher = AMOUNT_PATTERN.matcher(text);
        String amount = matcher.find() ? matcher.group(1) : "0";
        String lowered = text.toLowerCase(Locale.ROOT);
        String category = lowered.contains("饭") || lowered.contains("eat") || lowered.contains("dinner") ? "dining"
                : lowered.contains("租") || lowered.contains("rent") ? "rent"
                : lowered.contains("车") || lowered.contains("taxi") ? "transport"
                : "dining";
        AiRequest request = new AiRequest();
        request.setUserId(userId);
        request.setLedgerId(ledgerId);
        request.setProvider("clawledger-rule");
        request.setModel("builtin-parser");
        request.setScene("natural_booking");
        request.setInputText(text);
        request.setOutputText(category);
        request.setStatus("success");
        aiRequestRepository.save(request);
        return Map.of(
                "intent", "create_transaction",
                "confidence", 0.9,
                "suggested_payload", Map.of(
                        "type", "expense",
                        "direction", "out",
                        "amount", amount,
                        "currency", "CNY",
                        "title", text.length() > 48 ? text.substring(0, 48) : text,
                        "category_code", category
                )
        );
    }

    @Transactional
    public Map<String, Object> explainMonthly(UUID userId, UUID ledgerId, int year, int month) {
        ReportService.MonthlyReport report = reportService.monthly(ledgerId, userId, year, month);
        String summary = "This month income is %s, expense is %s, and balance is %s."
                .formatted(report.incomeTotal(), report.expenseTotal(), report.balance());
        AiRequest request = new AiRequest();
        request.setUserId(userId);
        request.setLedgerId(ledgerId);
        request.setProvider("clawledger-rule");
        request.setModel("builtin-explainer");
        request.setScene("report_explaining");
        request.setInputText(year + "-" + month);
        request.setOutputText(summary);
        request.setStatus("success");
        request.setCostAmount(BigDecimal.ZERO);
        aiRequestRepository.save(request);
        return Map.of(
                "summary", summary,
                "highlights", java.util.List.of(
                        "Income: " + report.incomeTotal(),
                        "Expense: " + report.expenseTotal(),
                        "Balance: " + report.balance()
                )
        );
    }
}
