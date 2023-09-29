package rosegold.dankclient.object;

import java.math.BigDecimal;

public class MovementRecap {
    public long start = 0L;
    public long duration = 0L;
    public double crates = 0.0; // Count in mogs
    public int fortune = 0;
    public BigDecimal moneyGained = new BigDecimal(0);
    public BigDecimal moneySpent = new BigDecimal(0);
    public BigDecimal randomMoneyGained = new BigDecimal(0);
    public int swings = 0;
    public int reports = 0;
    public double tokens = 0;
    public int blocks = 0;

    public MovementRecap(long startTimestamp, long duration, double crates, int fortune,
                         BigDecimal moneyGained, BigDecimal moneySpent, BigDecimal randomMoneyGained, int swings, int reports, double tokens, int blocks) {
        this.start = startTimestamp;
        this.duration = duration;
        this.crates = crates;
        this.fortune = fortune;
        this.moneyGained = moneyGained;
        this.moneySpent = moneySpent;
        this.randomMoneyGained = randomMoneyGained;
        this.swings = swings;
        this.reports = reports;
        this.tokens = tokens;
        this.blocks = blocks;
    }

    public MovementRecap() {}

    public MovementRecap add(MovementRecap other) {
        return new MovementRecap(
                0L,
                this.duration + other.duration,
                this.crates + other.crates,
                this.fortune + other.fortune,
                this.moneyGained.add(other.moneyGained),
                this.moneySpent.add(other.moneySpent),
                this.randomMoneyGained.add(other.randomMoneyGained),
                this.swings + other.swings,
                this.reports + other.reports,
                this.tokens + other.tokens,
                this.blocks + other.blocks
        );
    }

    @Override
    public String toString() {
        return "start: " + start + " duration: " + duration + " crates: " + crates + " fortune: " + fortune +
                " moneyGained: " + moneyGained.toString() + " moneySpent: " + moneySpent.toString() +
                " randomMoneyGained: " + randomMoneyGained + " swings: " + swings + " reports: " + reports +
                " tokens: " + tokens + " blocks: " + blocks;
    }
}
