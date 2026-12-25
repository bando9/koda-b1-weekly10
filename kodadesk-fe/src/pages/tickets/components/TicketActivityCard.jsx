import { Card } from "@/components/ui/card";

export function TicketActivityCard({ activities = [] }) {
  return (
    <Card className="flex flex-col gap-4 rounded-surface border border-border bg-surface p-6 shadow-none">
      <h2 className="text-section-heading text-text-primary">Activity</h2>

      <div className="flex flex-col gap-2.5">
        {activities.map((item, idx) => (
          <div
            key={item.id || idx}
            className="flex items-center justify-between gap-4 text-sm"
          >
            <span className="text-text-secondary">{item.label}</span>
            <span className="shrink-0 font-medium text-text-primary">
              {item.time}
            </span>
          </div>
        ))}
      </div>
    </Card>
  );
}
