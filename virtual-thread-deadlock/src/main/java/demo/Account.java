package demo;

import java.util.concurrent.locks.ReentrantLock;

public final class Account {

    private final int id;
    private final ReentrantLock lock = new ReentrantLock();
    private int balance;

    public Account(int id, int balance) {
        this.id = id;
        this.balance = balance;
    }

    public int id() {
        return id;
    }

    public int balance() {
        return balance;
    }

    public ReentrantLock lock() {
        return lock;
    }

    public void moveTo(Account target, int amount) {
        if (balance < amount) {
            throw new IllegalStateException("insufficient funds in account " + id);
        }
        balance -= amount;
        target.balance += amount;
    }
}
