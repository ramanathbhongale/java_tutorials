package exhaustive;

public sealed interface Payment permits Card, Upi, Wallet {
}
