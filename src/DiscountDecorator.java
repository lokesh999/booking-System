import java.util.List;

public abstract class DiscountDecorator implements PriceCalculator {
    protected final PriceCalculator wrapped;

    protected DiscountDecorator(PriceCalculator wrapped) {
        this.wrapped = wrapped;
    }
}
