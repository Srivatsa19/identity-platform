import { useEffect, useState } from "react";
import {
  getSessions,
  revokeSession,
  type Session,
} from "../api/sessions";

type SessionListProps = {
  onCurrentSessionRevoked: () => void;
};

export default function SessionList({ onCurrentSessionRevoked }: SessionListProps) {
  const [sessions, setSessions] = useState<Session[]>([]);
  const [loading, setLoading] = useState(true);
  const [revokingId, setRevokingId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getSessions()
      .then(setSessions)
      .catch(() => setError("Could not load sessions"))
      .finally(() => setLoading(false));
  }, []);

  async function handleRevoke(session: Session) {
    setError(null);
    setRevokingId(session.id);
    try {
      await revokeSession(session.id);
      if (session.current) {
        onCurrentSessionRevoked();
      } else {
        setSessions((previous) =>
          previous.filter((item) => item.id !== session.id)
        );
      }
    } catch {
      setError("Could not revoke session");
    } finally {
      setRevokingId(null);
    }
  }

  if (loading) {
    return <p>Loading sessions...</p>;
  }

  return (
    <section>
      <h2>Your active sessions</h2>
      {error && <p role="alert">{error}</p>}
      {sessions.length === 0 && <p>No active sessions found.</p>}
      <ul>
        {sessions.map((session) => (
          <li key={session.id}>
            <p>
              <strong>
                {session.current ? "Current session" : "Other session"}
              </strong>
            </p>
            <p>
              Created: {new Date(session.createdAt).toLocaleString()}
            </p>
            <p>
              Last active:{" "}
              {new Date(session.lastActivityAt).toLocaleString()}
            </p>
            <p>
              Expires: {new Date(session.expiresAt).toLocaleString()}
            </p>
            <button
              type="button"
              disabled={revokingId !== null}
              onClick={() => handleRevoke(session)}
            >
              {revokingId === session.id
                ? "Revoking..."
                : "Revoke session"}
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}