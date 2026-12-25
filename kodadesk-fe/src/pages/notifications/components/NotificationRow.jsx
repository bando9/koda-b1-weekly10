import { Link } from "react-router";
import { ArrowRight, Bell } from "lucide-react";
import { AppButton } from "@/components/shared/AppButton";
import { cn } from "@/lib/utils";

export function NotificationRow({ notification, onMarkAsRead }) {
  const { id, title, message, ticketId, time, isRead } = notification;

  return (
    <div
      className={cn(
        "flex flex-col gap-3 rounded-xl px-4 py-3.5 transition-colors sm:flex-row sm:items-center sm:justify-between sm:gap-4",
        isRead ? "bg-background/60" : "bg-primary-soft",
      )}
    >
      {/* Kiri: Ikon + Konten */}
      <div className="flex min-w-0 items-start gap-3">
        <Bell
          className="mt-0.5 h-4 w-4 shrink-0 text-text-secondary"
          aria-hidden="true"
        />

        <div className="flex min-w-0 flex-col gap-0.5">
          <div className="flex flex-wrap items-center gap-2">
            <p className="text-sm font-semibold text-text-primary">{title}</p>
            {!isRead && (
              <span className="inline-flex items-center gap-1 text-xs font-medium text-primary">
                <span
                  className="h-1.5 w-1.5 rounded-full bg-primary"
                  aria-hidden="true"
                />
                Unread
              </span>
            )}
          </div>

          <p className="text-xs leading-relaxed text-text-secondary">
            {message}
          </p>
        </div>
      </div>

      {/* Kanan: Timestamp + View Ticket + Mark as Read */}
      <div className="flex shrink-0 flex-wrap items-center gap-3 pl-7 sm:pl-0">
        <span className="text-xs text-text-secondary">{time}</span>

        {ticketId && (
          <Link
            to={`/tickets/${ticketId}`}
            className="inline-flex items-center gap-1 text-xs font-semibold text-primary hover:underline"
          >
            <span>View Ticket</span>
            <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
          </Link>
        )}

        {!isRead && (
          <AppButton
            type="button"
            variant="secondary"
            size="sm"
            onClick={() => onMarkAsRead?.(id)}
            className="bg-surface text-xs text-primary hover:bg-surface/80"
          >
            Mark as Read
          </AppButton>
        )}
      </div>
    </div>
  );
}
