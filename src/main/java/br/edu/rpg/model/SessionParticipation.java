package br.edu.rpg.model;

public class SessionParticipation {

    private Long sessionId;
    private Long characterId;
    private int xpEarned;
    private boolean attended;

    public SessionParticipation(Long sessionId, Long characterId, int xpEarned, boolean attended) {
        setSessionId(sessionId);
        setCharacterId(characterId);
        setXpEarned(xpEarned);
        this.attended = attended;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = Validate.required(sessionId, "sessionId");
    }

    public Long getCharacterId() {
        return characterId;
    }

    public void setCharacterId(Long characterId) {
        this.characterId = Validate.required(characterId, "characterId");
    }

    public int getXpEarned() {
        return xpEarned;
    }

    public void setXpEarned(int xpEarned) {
        this.xpEarned = Validate.atLeast(xpEarned, 0, "xpEarned");
    }

    public boolean isAttended() {
        return attended;
    }

    public void setAttended(boolean attended) {
        this.attended = attended;
    }
}
