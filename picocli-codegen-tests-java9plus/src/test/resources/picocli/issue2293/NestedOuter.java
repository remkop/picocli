package picocli.issue2293;

import picocli.CommandLine;

class NestedOuter {
    @CommandLine.Command(name = "na", subcommands = NestedOuter.NestedB.class)
    static class NestedA { }

    @CommandLine.Command(name = "nb", subcommands = NestedOuter.NestedA.class)
    static class NestedB { }
}
