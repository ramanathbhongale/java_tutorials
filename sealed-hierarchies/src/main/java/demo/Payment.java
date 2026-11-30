package demo;

public sealed interface Payment permits Card, Upi {
}
