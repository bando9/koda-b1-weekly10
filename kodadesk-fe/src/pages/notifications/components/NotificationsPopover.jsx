import { useState } from "react";
import { useNavigate } from "react-router";
import { Bell, X } from "lucide-react";
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/components/ui/popover";
import { AppButton } from "@/components/shared/AppButton";
import { useNotifications } from "@/contexts/NotificationContext";
import { cn } from "@/lib/utils";

export function NotificationsPopover() {
  const navigate = useNavigate();
  const { notifications, unreadCount, markAsRead, markAllAsRead } =
    useNotifications();
  const [open, setOpen] = useState(false);

  // Tampilkan maksimal 3 notifikasi terbaru di dalam popover
  const previewItems = notifications.slice(0, 3);

  const handleItemClick = (item) => {
    if (!item.isRead) {
      markAsRead(item.id);
    }
    setOpen(false);
    if (item.ticketId) {
      navigate(`/tickets/${item.ticketId}`);
    }
  };

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger
        type="button"
        aria-label="Notifications"
        className="relative flex h-9 items-center gap-1.5 rounded-lg border border-border bg-surface px-2.5 text-text-primary transition-colors hover:bg-background"
      >
        <Bell className="h-4 w-4" aria-hidden="true" />
        {unreadCount > 0 && (
          <span className="inline-flex h-5 min-w-5 items-center justify-center rounded-full bg-primary px-1.5 text-[11px] font-semibold text-white">
            {unreadCount}
          </span>
        )}
      </PopoverTrigger>

      <PopoverContent
        align="end"
        sideOffset={8}
        className="w-85 rounded-surface border border-border bg-surface p-5 shadow-lg"
      >
        {/* Header */}
        <div className="flex items-center justify-between gap-2">
          <h3 className="text-base font-semibold text-text-primary">
            Notifications
          </h3>
          <button
            type="button"
            onClick={() => setOpen(false)}
            aria-label="Close notifications"
            className="flex h-6 w-6 items-center justify-center rounded-md text-primary transition-colors hover:bg-primary-soft"
          >
            <X className="h-4 w-4" aria-hidden="true" />
          </button>
        </div>

        {/* Mark All as Read */}
        {unreadCount > 0 && (
          <div className="mt-2">
            <button
              type="button"
              onClick={markAllAsRead}
              className="text-xs font-semibold text-primary hover:underline"
            >
              Mark All as Read
            </button>
          </div>
        )}

        <div className="my-3 border-t border-border" />

        {/* Preview List */}
        {previewItems.length === 0 ? (
          <p className="py-6 text-center text-xs text-text-secondary">
            You’re all caught up.
          </p>
        ) : (
          <div className="flex flex-col gap-2.5">
            {previewItems.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => handleItemClick(item)}
                className={cn(
                  "flex w-full flex-col gap-1 rounded-xl p-3 text-left transition-colors",
                  item.isRead
                    ? "bg-background/60 hover:bg-background"
                    : "bg-primary-soft hover:bg-primary-soft/80",
                )}
              >
                <div className="flex items-center gap-2">
                  {!item.isRead && (
                    <span
                      className="h-2 w-2 shrink-0 rounded-full bg-primary"
                      aria-hidden="true"
                    />
                  )}
                  <span
                    className={cn(
                      "text-xs font-semibold",
                      item.isRead ? "text-text-primary" : "text-primary",
                    )}
                  >
                    {item.title}
                  </span>
                </div>
                <p className="text-xs leading-relaxed text-text-primary">
                  {item.message}
                </p>
                <span className="text-[11px] text-text-secondary">
                  22 Dec 2026 · {item.time}
                </span>
              </button>
            ))}
          </div>
        )}

        {/* Footer Action */}
        <div className="mt-4">
          <AppButton
            type="button"
            variant="secondary"
            size="sm"
            onClick={() => {
              setOpen(false);
              navigate("/notifications");
            }}
            className="w-full"
          >
            View All Notifications
          </AppButton>
        </div>
      </PopoverContent>
    </Popover>
  );
}
