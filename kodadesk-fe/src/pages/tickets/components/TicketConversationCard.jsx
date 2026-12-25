import { useState } from "react";
import { Card } from "@/components/ui/card";
import { AppButton } from "@/components/shared/AppButton";
import { TicketCommentItem } from "@/components/shared/TicketCommentItem";

export function TicketConversationCard({
  comments = [],
  canReply = false,
  onSendReply,
}) {
  const [replyText, setReplyText] = useState("");
  const [isSending, setIsSending] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!replyText.trim()) return;

    setIsSending(true);
    try {
      await onSendReply?.(replyText.trim());
      setReplyText("");
    } finally {
      setIsSending(false);
    }
  };

  return (
    <Card className="flex flex-col gap-4 rounded-surface border border-border bg-surface p-6 shadow-none">
      <h2 className="text-section-heading text-text-primary">Conversation</h2>

      {comments.length === 0 ? (
        <p className="text-body text-text-secondary">No public replies yet.</p>
      ) : (
        <div className="flex flex-col gap-3">
          {comments.map((comment) => (
            <TicketCommentItem
              key={comment.id}
              variant={comment.isInternal ? "internal" : "public"}
              author={`${comment.author} · ${comment.role} · ${comment.createdAt}`}
              message={comment.message}
            />
          ))}
        </div>
      )}

      {canReply && (
        <form onSubmit={handleSubmit} className="flex flex-col gap-3 pt-2">
          <span className="text-xs font-semibold text-primary">
            Public Reply
          </span>
          <textarea
            rows={2}
            value={replyText}
            onChange={(e) => setReplyText(e.target.value)}
            placeholder="Write a public reply..."
            className="w-full resize-y rounded-control border border-border bg-surface px-3.5 py-2.5 text-sm text-text-primary outline-none transition-colors placeholder:text-text-secondary focus:border-primary"
          />
          <div className="flex items-center justify-end gap-2.5">
            <AppButton type="button" variant="secondary" size="sm">
              Attach File
            </AppButton>
            <AppButton
              type="submit"
              variant="primary"
              size="sm"
              isLoading={isSending}
            >
              Send Reply
            </AppButton>
          </div>
        </form>
      )}
    </Card>
  );
}
