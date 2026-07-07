// DI 적용 전: 문자열로 커피 종류를 지정 → Coffee 내부 if-else에 의존
public class Main {

    public static void main(String[] args) {
        Coffee hotCoffee     = new Coffee("hot");
        Coffee iceCoffee     = new Coffee("ice");
        // ★ ThinIce 추가 시:
        //   1) Main에 아래 코드 추가
        //   2) Coffee.coffeeType() 내부 else if 블록도 함께 수정 필요 → 비즈니스 로직 변경!
        Coffee thinIceCoffee = new Coffee("thinIce");

        hotCoffee.coffeeType();      // 나는 따뜻한 아메리카노
        iceCoffee.coffeeType();      // 나는 차가운 아메리카노
        thinIceCoffee.coffeeType();  // 나는 연한 아이스 아메리카노
    }
}
