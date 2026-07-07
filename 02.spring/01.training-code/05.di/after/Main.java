// DI 적용 후: 구현체 결정과 주입은 외부(Main)에서만 담당
public class Main {

    public static void main(String[] args) {
        // 구현체를 외부에서 생성하여 Coffee에 주입 (의존성 주입)
        Coffee hotCoffee     = new Coffee(new Hot());
        Coffee iceCoffee     = new Coffee(new Ice());
        Coffee thinIceCoffee = new Coffee(new ThinIce()); // ← 여기만 추가! Coffee 내부 변경 없음

        hotCoffee.coffeeType();      // 나는 따뜻한 아메리카노
        iceCoffee.coffeeType();      // 나는 차가운 아메리카노
        thinIceCoffee.coffeeType();  // 나는 연한 아이스 아메리카노
    }
}
