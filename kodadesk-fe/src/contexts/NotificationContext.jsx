import { createContext, useContext, useMemo, useState } from "react";

const NotificationContext = createContext(null);

// Mock data sementara sesuai tampilan re-notif-unread1.png & re-notif-all.png
// Nanti tinggal diganti fetch GET /api/notifications dari backend
const INITIAL_NOTIFICATIONS = [
  {
    id: 1,
    title: "Ticket resolved",
    message: "KD-0502 has been resolved.",
    ticketId: "KD-0502",
    time: "10:00 WIB",
    isRead: false,
  },
  {
    id: 2,
    title: "Approval rejected",
    message: "Your laptop request KD-0503 has been rejected.",
    ticketId: "KD-0503",
    time: "09:20 WIB",
    isRead: false,
  },
  {
    id: 3,
    title: "Approval approved",
    message: "Your VPN access request KD-0502 has been approved.",
    ticketId: "KD-0502",
    time: "09:10 WIB",
    isRead: true,
  },
];

export function NotificationProvider({ children }) {
  const [notifications, setNotifications] = useState(INITIAL_NOTIFICATIONS);

  const unreadCount = useMemo(
    () => notifications.filter((item) => !item.isRead).length,
    [notifications],
  );

  const markAsRead = (id) => {
    setNotifications((prev) =>
      prev.map((item) => (item.id === id ? { ...item, isRead: true } : item)),
    );
  };

  const markAllAsRead = () => {
    setNotifications((prev) => prev.map((item) => ({ ...item, isRead: true })));
  };

  const value = {
    notifications,
    unreadCount,
    markAsRead,
    markAllAsRead,
  };

  return (
    <NotificationContext.Provider value={value}>
      {children}
    </NotificationContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useNotifications() {
  const ctx = useContext(NotificationContext);
  if (!ctx) {
    throw new Error(
      "useNotifications must be used inside NotificationProvider",
    );
  }
  return ctx;
}
