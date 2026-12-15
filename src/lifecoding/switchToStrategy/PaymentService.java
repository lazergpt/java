package lifecoding.switchToStrategy;

// Задача на переделку switch в паттерн стартегия

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static lifecoding.switchToStrategy.PaymentType.CARD;

/**
 * Проблемы в реализации
 *
 * 1. Нарушение принципа открытости/закрытости (OCP). Чтобы добавить новый способ оплаты, придётся менять PaymentService: дописывать ещё один case в switch. Класс не закрыт для модификации.
 * 2. Нарушение принципа единственной ответственности (SRP). Сервис сам решает, какой метод вызвать, и при этом хранит реализацию всех способов оплаты. Логика выбора способа и сама логика оплаты смешаны в одном классе.
 * 3. Отсутствие обработки неизвестных значений.
 */
enum PaymentType { CARD, SBP, CASH }

final class PaymentService {
    Receipt pay(PaymentType type, PaymentRequest request) {
        return switch (type) {
            case CARD -> payByCard(request);
            case SBP -> payBySbp(request);
            case CASH -> payByCash(request);
        };
    }

    private Receipt payByCard(PaymentRequest request) { }
    private Receipt payBySbp(PaymentRequest request) { }
    private Receipt payByCash(PaymentRequest request) { }
}

// Правильная реализация
class PaymentService {
    final Map<PaymentType, PaymentStrategy> strategiesMap;

    public PaymentService(List<PaymentStrategy> paymentStrategyList) {
        strategiesMap = paymentStrategyList.stream().collect(Collectors.toUnmodifiableMap(PaymentStrategy::getPaymentType, Function.identity()));
    }

    Receipt pay(PaymentType type, PaymentRequest request) {
        return Optional.ofNullable(strategiesMap.get(type)).orElseThrow(UnsupportedOperationException::new).pay(request);
    }
}

interface PaymentStrategy
{
    Receipt pay(PaymentRequest paymentRequest);
    public PaymentType getPaymentType();
}

class CardPaymentStrategy{
    public Receipt pay(PaymentRequest request){/*реализация из pay by card*/};
    public PaymentType getPaymentType(){return CARD;};
}

class SpbPaymentStrategy{
    public Receipt pay(PaymentRequest request){/*реализация из spb*/};
    public PaymentType getPaymentType(){return PaymentType.SBP;};
}

class CashPaymentStrategy{
    public Receipt pay(PaymentRequest request){/*реализация из pay by card*/};
    public PaymentType getPaymentType(){return PaymentType.CASH;};
}

// можно сделать сборку мапы не в конструкторе, а через дополнительный класс и инжектить уже его