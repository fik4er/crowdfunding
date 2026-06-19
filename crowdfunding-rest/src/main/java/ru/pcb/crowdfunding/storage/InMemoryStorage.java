package ru.pcb.crowdfunding.storage;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.ParticipantResponse;
import ru.pcb.crowdfunding.dto.PaymentResponse;
import ru.pcb.crowdfunding.dto.UserResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {
    public final Map<Long, UserResponse> users = new ConcurrentHashMap<>();
    public final Map<Long, CampaignResponse> campaigns = new ConcurrentHashMap<>();
    public final AtomicLong userSequence = new AtomicLong(0);
    public final AtomicLong campaignSequence = new AtomicLong(0);
    public final Map<Long, ParticipantResponse> participants = new ConcurrentHashMap<>();
    public final Map<Long, PaymentResponse> payments = new ConcurrentHashMap<>();
    public final AtomicLong participantIdGenerator = new AtomicLong(1);
    public final AtomicLong paymentIdGenerator = new AtomicLong(1);
    @PostConstruct
    public void init() {
        // Тестовый пользователь
        UserResponse u1 = UserResponse.builder()
                .id(userSequence.incrementAndGet())
                .firstName("Иван")
                .lastName("Иванов")
                .email("ivan@example.com")
                .shippingAddress("г. Москва, ул. Ленина 1")
                .campaignsCount(0)
                .build();
        users.put(u1.getId(), u1);
    }
}