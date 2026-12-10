package io.learning.agentic.ep22;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep22.Main */
public final class Main {

    public static void main(String[] args) {
        simpleReadsGoToTheSmallModel();
        writesGoToTheLargeModel();
        routingSavesRealMoney();
        System.out.println("ep22 self-check passed");
    }

    private static void simpleReadsGoToTheSmallModel() {
        var router = new Router();
        assert router.choose(new Router.Task("status lookup", false, 3, false)) == Router.Tier.SMALL;
        assert router.choose(new Router.Task("triage narrative", true, 4, false)) == Router.Tier.MID;
    }

    private static void writesGoToTheLargeModel() {
        var router = new Router();
        assert router.choose(new Router.Task("refund", false, 2, true)) == Router.Tier.LARGE
                : "an irreversible write is not where you save money";
    }

    private static void routingSavesRealMoney() {
        var router = new Router();
        var small = new Router.Task("status", false, 3, false);
        var large = new Router.Task("status", false, 3, true);
        assert router.relativeCost(small, 1000) < router.relativeCost(large, 1000);
        assert router.relativeCost(small, 1000) == 1000 : router.relativeCost(small, 1000);
    }

    private Main() {
    }
}
