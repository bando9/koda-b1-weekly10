import { Bell } from "lucide-react";

export function NotificationsEmptyState({
  title = "You’re all caught up",
  description = "New notifications will appear here.",
}) {
  return (
    <div className="flex flex-col items-center justify-center gap-2 rounded-xl bg-background/50 px-6 py-16 text-center">
      <Bell className="h-5 w-5 text-text-secondary" aria-hidden="true" />
      <p className="text-base font-semibold text-text-primary">{title}</p>
      <p className="text-xs text-text-secondary">{description}</p>
    </div>
  );
}
