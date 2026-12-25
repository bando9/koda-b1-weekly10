import { Card } from "@/components/ui/card";

export function TicketInfoCard({ ticket }) {
  const rows = [
    { label: "Requester", value: ticket.requester },
    { label: "Category", value: ticket.category },
    { label: "Ticket Type", value: ticket.ticketType },
    { label: "Support Team", value: ticket.supportTeam },
    { label: "Assigned Agent", value: ticket.assignee || "Unassigned" },
    { label: "Created", value: ticket.createdAt },
    { label: "Last Updated", value: ticket.updatedAt },
  ];

  return (
    <Card className="flex flex-col gap-4 rounded-surface border border-border bg-surface p-6 shadow-none">
      <h2 className="text-section-heading text-text-primary">
        Ticket information
      </h2>

      <div className="flex flex-col gap-3">
        {rows.map((row) => (
          <div
            key={row.label}
            className="flex items-center justify-between gap-4 text-sm"
          >
            <span className="text-text-secondary">{row.label}</span>
            <span className="text-right font-medium text-text-primary">
              {row.value}
            </span>
          </div>
        ))}
      </div>
    </Card>
  );
}
