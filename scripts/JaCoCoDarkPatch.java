import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Injects a dark-mode &lt;style&gt; block into every JaCoCo HTML report file. Invoked by the Maven
 * "dark" profile via exec-maven-plugin's java goal.
 *
 * <p>Usage (Maven handles this automatically with -Pdark): mainClass: edu.rit.cs.JacocoDarkPatch
 * args: <path-to-jacoco-report-dir> (default: target/site/jacoco)
 *
 * @author Gavin Borne
 */
public class JaCoCoDarkPatch {
  private static final String MARKER = "<style id=\"jacoco-dark-mode\">";

  private static final String DARK_CSS =
      MARKER
          + "\n"
          + "  /* ── base ── */\n"
          + "  body, html {\n"
          + "    background: #1e1e1e !important;\n"
          + "    color: #d4d4d4 !important;\n"
          + "  }\n"
          + "  /* ── top bar / header ── */\n"
          + "  #topbar, .breadcrumb {\n"
          + "    background: #2d2d2d !important;\n"
          + "    border-bottom: 1px solid #444 !important;\n"
          + "  }\n"
          + "  #topbar a, .breadcrumb a { color: #9cdcfe !important; }\n"
          + "  /* ── footer ── */\n"
          + "  #footer {\n"
          + "    background: #2d2d2d !important;\n"
          + "    color: #888 !important;\n"
          + "    border-top: 1px solid #444 !important;\n"
          + "  }\n"
          + "  /* ── main content ── */\n"
          + "  #content { background: #1e1e1e !important; }\n"
          + "  h1,h2,h3,td,th,p,span,div { color: #d4d4d4 !important; }\n"
          + "  a { color: #9cdcfe !important; }\n"
          + "  a:visited { color: #c586c0 !important; }\n"
          + "  /* ── coverage tables ── */\n"
          + "  table.coverage, table.coverage th, table.coverage td,\n"
          + "  .coverageTable, .coverageTable th, .coverageTable td {\n"
          + "    background: #252526 !important;\n"
          + "    border-color: #444 !important;\n"
          + "    color: #d4d4d4 !important;\n"
          + "  }\n"
          + "  table.coverage tr:hover td, .coverageTable tr:hover td {\n"
          + "    background: #2a2d2e !important;\n"
          + "  }\n"
          + "  table.coverage thead tr, .coverageTable thead tr {\n"
          + "    background: #2d2d2d !important;\n"
          + "  }\n"
          + "  /* ── coverage bar colors ── */\n"
          + "  .crd { background: #4d1f1f !important; }\n"
          + "  .cpc { background: #1f3d1f !important; }\n"
          + "  .bar span.red { background: #c0392b !important; }\n"
          + "  .bar span.grn { background: #27ae60 !important; }\n"
          + "  /* ── source view ── */\n"
          + "  pre.source, .source {\n"
          + "    background: #1e1e1e !important;\n"
          + "    color: #d4d4d4 !important;\n"
          + "    border: 1px solid #444 !important;\n"
          + "  }\n"
          + "  span.fc { background: #1f3d1f !important; color: #d4d4d4 !important; }\n"
          + "  span.pc { background: #3d3d1f !important; color: #d4d4d4 !important; }\n"
          + "  span.nc { background: #4d1f1f !important; color: #d4d4d4 !important; }\n"
          + "  span.ni { color: #858585 !important; }\n"
          + "  /* ── session table ── */\n"
          + "  table#sessions th, table#sessions td {\n"
          + "    background: #252526 !important;\n"
          + "    border-color: #444 !important;\n"
          + "    color: #d4d4d4 !important;\n"
          + "  }\n"
          + "</style>\n";

  public static void main(String[] args) throws IOException {
    String reportDir = args.length > 0 ? args[0] : "target/site/jacoco";
    Path root = Paths.get(reportDir);

    if (!Files.isDirectory(root)) {
      System.err.println("[jacoco-dark] Report dir not found: " + root.toAbsolutePath());
      System.exit(1);
    }

    AtomicInteger patched = new AtomicInteger();

    Files.walkFileTree(
        root,
        new SimpleFileVisitor<>() {
          @Override
          public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
              throws IOException {
            if (file.toString().endsWith(".html")) {
              if (patchFile(file)) patched.incrementAndGet();
            }
            return FileVisitResult.CONTINUE;
          }
        });

    System.out.println(
        "[jacoco-dark] Patched " + patched.get() + " HTML file(s) in " + root.toAbsolutePath());
  }

  private static boolean patchFile(Path file) throws IOException {
    String content = Files.readString(file, StandardCharsets.UTF_8);

    if (content.contains(MARKER)) return false; // already patched
    if (!content.contains("</head>")) return false; // not a real HTML file

    String patched = content.replace("</head>", DARK_CSS + "</head>");
    Files.writeString(file, patched, StandardCharsets.UTF_8);
    return true;
  }
}
