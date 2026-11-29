package picocli.issue2293;

import picocli.CommandLine;

@CommandLine.Command(name = "bad", subcommands = SelfRef.class)
class SelfRef { }
