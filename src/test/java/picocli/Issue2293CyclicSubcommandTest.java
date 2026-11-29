package picocli;

import org.junit.Test;
import picocli.CommandLine.Command;
import picocli.CommandLine.InitializationException;
import picocli.CommandLine.Model.CommandSpec;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for https://github.com/remkop/picocli/issues/2293:
 * an indirect cycle in the subcommand hierarchy (A -&gt; B -&gt; A) used to recurse
 * until StackOverflowError; it should now fail fast with a descriptive InitializationException.
 */
public class Issue2293CyclicSubcommandTest {

    @Command(name = "a", subcommands = CycleB.class)
    static class CycleA { }

    @Command(name = "b", subcommands = CycleA.class)
    static class CycleB { }

    @Command(name = "r", subcommands = Mid.class)
    static class Root3 { }

    @Command(name = "m", subcommands = Leaf.class)
    static class Mid { }

    @Command(name = "l", subcommands = Root3.class)
    static class Leaf { }

    @Command(name = "shared")
    static class Shared { }

    @Command(name = "left", subcommands = Shared.class)
    static class Left { }

    @Command(name = "right", subcommands = Shared.class)
    static class Right { }

    @Command(name = "root", subcommands = {Left.class, Right.class})
    static class Root { }

    @Test
    public void testTwoClassCycle() {
        try {
            new CommandLine(new CycleA());
            fail("Expected InitializationException");
        } catch (InitializationException ex) {
            assertEquals("cyclic subcommand hierarchy: picocli.Issue2293CyclicSubcommandTest$CycleA -> picocli.Issue2293CyclicSubcommandTest$CycleB -> picocli.Issue2293CyclicSubcommandTest$CycleA", ex.getMessage());
        }
    }

    @Test
    public void testCycleDetectedFromMiddleOfChain() {
        try {
            new CommandLine(new CycleB());
            fail("Expected InitializationException");
        } catch (InitializationException ex) {
            assertEquals("cyclic subcommand hierarchy: picocli.Issue2293CyclicSubcommandTest$CycleB -> picocli.Issue2293CyclicSubcommandTest$CycleA -> picocli.Issue2293CyclicSubcommandTest$CycleB", ex.getMessage());
        }
    }

    @Test
    public void testThreeClassCycle() {
        try {
            new CommandLine(new Root3());
            fail("Expected InitializationException");
        } catch (InitializationException ex) {
            assertEquals("cyclic subcommand hierarchy: picocli.Issue2293CyclicSubcommandTest$Root3 -> picocli.Issue2293CyclicSubcommandTest$Mid -> picocli.Issue2293CyclicSubcommandTest$Leaf -> picocli.Issue2293CyclicSubcommandTest$Root3", ex.getMessage());
        }
    }

    @Test
    public void testCycleViaCommandSpecFactory() {
        try {
            CommandSpec.forAnnotatedObject(CycleA.class);
            fail("Expected InitializationException");
        } catch (InitializationException ex) {
            assertTrue(ex.getMessage(), ex.getMessage().startsWith("cyclic subcommand hierarchy: "));
        }
    }

    @Test
    public void testModelBuildingOnSameThreadAfterCycleException() {
        try {
            new CommandLine(new CycleA());
            fail("Expected InitializationException");
        } catch (InitializationException expected) { }
        // the ThreadLocal expansion stack must be clean again: retrying the SAME cycle on the same
        // thread fails with the identical message (not corrupted state), and an unrelated build works
        try {
            new CommandLine(new CycleA());
            fail("Expected InitializationException");
        } catch (InitializationException ex) {
            assertEquals("cyclic subcommand hierarchy: picocli.Issue2293CyclicSubcommandTest$CycleA -> picocli.Issue2293CyclicSubcommandTest$CycleB -> picocli.Issue2293CyclicSubcommandTest$CycleA", ex.getMessage());
        }
        CommandLine ok = new CommandLine(new Root());
        assertTrue(ok.getSubcommands().containsKey("left"));
    }

    static class OnceFactory implements CommandLine.IFactory {
        boolean built;
        public <K> K create(Class<K> cls) throws Exception {
            if (!built) {
                built = true;
                new CommandLine(new Shared()); // unrelated nested model build on the same thread
            }
            return cls.getDeclaredConstructor().newInstance();
        }
    }

    @Test
    public void testFactoryBuildingUnrelatedCommandLineDoesNotInterfere() {
        CommandLine cmd = new CommandLine(new Root(), new OnceFactory());
        assertTrue(cmd.getSubcommands().containsKey("left"));
        assertTrue(cmd.getSubcommands().containsKey("right"));
    }

    @Test
    public void testSharedSubcommandClassInDifferentBranchesIsAllowed() {
        CommandLine cmd = new CommandLine(new Root()); // diamond reuse is not a cycle: must not throw
        assertTrue(cmd.getSubcommands().containsKey("left"));
        assertTrue(cmd.getSubcommands().containsKey("right"));
        assertTrue(cmd.getSubcommands().get("left").getSubcommands().containsKey("shared"));
        assertTrue(cmd.getSubcommands().get("right").getSubcommands().containsKey("shared"));
    }
}
