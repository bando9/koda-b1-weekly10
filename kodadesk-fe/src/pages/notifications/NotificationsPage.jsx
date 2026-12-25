import { useMemo, useState } from "react";
import { Card } from "@/components/ui/card";
import { AppButton } from "@/components/shared/AppButton";
import { useNotifications } from "@/contexts/NotificationContext";
import { NotificationRow } from "./components/NotificationRow";
import { NotificationsEmptyState } from "./components/NotificationsEmptyState";
import { cn } from "@/lib/utils";

const FILTER_TABS = [
  { label: "All", value: "ALL" },
  { label: "Unread", value: "UNREAD" },
];

export function NotificationsPage() {
  const { notifications, unreadCount, markAsRead, markAllAsRead } =
    useNotifications();
  const [activeTab, setActiveTab] = useState("ALL");

  const filteredNotifications = useMemo(() => {
    if (activeTab === "UNREAD") {
      return notifications.filter((item) => !item.isRead);
    }
    return notifications;
  }, [notifications, activeTab]);

  return (
    <div className="flex flex-col gap-6">
      {/* Page Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex flex-col gap-1">
          <h1 className="text-page-heading text-text-primary">Notifications</h1>
          <p className="text-body text-text-secondary">
            Review recent activity for your tickets.
          </p>
        </div>

        {/* Tombol Mark All as Read hanya muncul jika masih ada unread */}
        {unreadCount > 0 && (
          <AppButton
            type="button"
            variant="secondary"
            onClick={markAllAsRead}
            className="w-full sm:w-auto"
          >
            Mark All as Read
          </AppButton>
        )}
      </div>

      {/* Main Card */}
      <Card className="flex flex-col gap-4 rounded-surface border border-border bg-surface p-5 shadow-none">
        {/* Filter Tabs: All / Unread */}
        <div className="flex items-center gap-2">
          {FILTER_TABS.map((tab) => {
            const isActive = activeTab === tab.value;
            return (
              <button
                key={tab.value}
                type="button"
                onClick={() => setActiveTab(tab.value)}
                className={cn(
                  "rounded-control px-3.5 py-2 text-sm font-medium transition-colors",
                  isActive
                    ? "bg-primary text-white"
                    : "border border-border bg-surface text-text-primary hover:bg-background",
                )}
              >
                {tab.label}
              </button>
            );
          })}
        </div>

        {/* List / Empty State */}
        {filteredNotifications.length === 0 ? (
          <NotificationsEmptyState />
        ) : (
          <div className="flex flex-col gap-3">
            {filteredNotifications.map((notification) => (
              <NotificationRow
                key={notification.id}
                notification={notification}
                onMarkAsRead={markAsRead}
              />
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
