package tc.oc.pgm.command;

import static net.kyori.adventure.text.Component.text;

import java.util.Locale;
import java.util.Map;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.match.MatchPhase;
import tc.oc.pgm.api.party.Competitor;
import tc.oc.pgm.host.HostInfo;
import tc.oc.pgm.score.ScoreMatchModule;
import tc.oc.pgm.util.Audience;

/**
 * Internal, RCON-only status line for the Velocity proxy's {@code /servers} command - avoids
 * scraping the human-formatted {@code /match}/{@code /map} output (colour codes, translated
 * strings, decorative characters). A console/RCON sender already has full permissions in Bukkit,
 * so this intentionally has no permission node.
 *
 * <p>Output is a single line, fields separated by {@code \u0001} (a byte that can never appear in
 * a Minecraft display name, unlike {@code |}):
 *
 * <pre>
 * PHASE\u0001MAP_NAME\u0001SCORE_TEXT\u0001PARTICIPANTS\u0001MAX_PARTICIPANTS\u0001OBSERVERS
 * </pre>
 *
 * {@code PHASE} is {@code WAITING} (host lobby placeholder, or claimed but not yet {@code
 * /start}'d) or one of {@link MatchPhase}'s own names. {@code MAP_NAME} and {@code SCORE_TEXT}
 * are empty unless a real map is actually {@code RUNNING}.
 */
public final class RemoteStatusCommand {

  private static final char FIELD_SEPARATOR = '\u0001';

  @Command("remotestatus")
  @CommandDescription("Internal: machine-readable match status for the Velocity proxy")
  public void remoteStatus(Audience viewer, Match match) {
    boolean onPlaceholder = "lop".equals(match.getMap().getId());
    boolean waiting = onPlaceholder || HostInfo.isWaiting(match);

    String phase = waiting ? "WAITING" : match.getPhase().name();
    boolean running = !waiting && match.getPhase() == MatchPhase.RUNNING;

    String mapName = (onPlaceholder || !running) ? "" : match.getMap().getName();
    String scoreText = running ? buildScoreText(match) : "";

    viewer.sendMessage(text(String.join(
        String.valueOf(FIELD_SEPARATOR),
        phase,
        mapName,
        scoreText,
        String.valueOf(match.getParticipants().size()),
        String.valueOf(match.getMaxPlayers()),
        String.valueOf(match.getObservers().size()))));
  }

  private String buildScoreText(Match match) {
    ScoreMatchModule smm = match.getModule(ScoreMatchModule.class);
    if (smm == null) return "";

    StringBuilder sb = new StringBuilder();
    for (Map.Entry<Competitor, Double> entry : smm.getScores().entrySet()) {
      if (sb.length() > 0) sb.append(',');
      sb.append(entry.getKey().getNameLegacy()).append(':').append(formatScore(entry.getValue()));
    }
    return sb.toString();
  }

  private String formatScore(double score) {
    return score == Math.floor(score)
        ? String.valueOf((long) score)
        : String.format(Locale.ROOT, "%.1f", score);
  }
}
