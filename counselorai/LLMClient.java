package counselorai;

/** Minimal interface for optional LLM-backed feedback. */
public interface LLMClient {
    /**
     * Return a helpful response text for the given prompt.
     * Implementations may throw runtime exceptions on failure.
     */
    String complete(String systemPrompt, String userPrompt);
}

