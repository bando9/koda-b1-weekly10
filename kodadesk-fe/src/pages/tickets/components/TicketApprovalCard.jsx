import { Card } from "@/components/ui/card";
import { StatusBadge } from "@/components/shared/StatusBadge";
import { getApprovalMeta } from "../ticketRules";

export function TicketApprovalCard({ ticket }) {
  const metaText = getApprovalMeta(ticket);

  return (
    <Card className="flex flex-col gap-3 rounded-surface border border-border bg-surface p-6 shadow-none">
      <h2 className="text-section-heading text-text-primary">Approval</h2>
      <div>
        <StatusBadge status={ticket.approvalStatus} />
      </div>
      {metaText && (
        <p className="text-xs leading-relaxed text-text-secondary">
          {metaText}
        </p>
      )}
    </Card>
  );
}
