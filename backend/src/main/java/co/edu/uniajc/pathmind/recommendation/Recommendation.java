package co.edu.uniajc.pathmind.recommendation;

import co.edu.uniajc.pathmind.catalog.Program;
import java.util.List;

public record Recommendation(Program program, int affinity, List<String> matches, String explanation) { }
