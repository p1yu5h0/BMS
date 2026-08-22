package factory;

import enums.PaymentType;
import strategy.payment.CardPaymentStrategy;
import strategy.payment.PaymentStrategy;
import strategy.payment.UpiPaymentStrategy;

public class PaymentStrategyFactory {
    public static PaymentStrategy getPaymentStrategy(PaymentType paymentType) {
        switch (paymentType) {
            case CARD: return new CardPaymentStrategy();
            case UPI: return new UpiPaymentStrategy();
            default: throw new IllegalArgumentException("Unknown payment type");
        }
    }
}
