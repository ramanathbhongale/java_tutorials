package demo;

public sealed interface Card extends Payment permits Visa, Mastercard, Amex {
}
