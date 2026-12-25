import {
  BarChart3,
  Bell,
  ClipboardCheck,
  History,
  Layers,
  LayoutGrid,
  Plus,
  Ticket,
  User,
  Users,
  UsersRound,
} from "lucide-react";

export const NAV_GROUPS = [
  {
    id: "workspace",
    label: "WORKSPACE",
    items: [
      {
        label: "Dashboard",
        path: "/dashboard",
        icon: LayoutGrid,
        allowedRoles: ["REQUESTER", "AGENT", "SUPERVISOR", "ADMIN"],
      },
      {
        label: "My Tickets",
        path: "/my-tickets",
        icon: Ticket,
        allowedRoles: ["REQUESTER"],
      },
      {
        label: "Create Ticket",
        path: "/tickets/new",
        icon: Plus,
        allowedRoles: ["REQUESTER"],
      },
      {
        label: "My Assigned Tickets",
        path: "/assigned-tickets",
        icon: Ticket,
        allowedRoles: ["AGENT"],
      },
      {
        label: "Team Tickets",
        path: "/team-tickets",
        icon: Ticket,
        allowedRoles: ["SUPERVISOR"],
      },
      {
        label: "Approval Requests",
        path: "/approvals",
        icon: ClipboardCheck,
        allowedRoles: ["SUPERVISOR"],
      },
      {
        label: "Reports",
        path: "/reports",
        icon: BarChart3,
        allowedRoles: ["SUPERVISOR"],
      },
    ],
  },
  {
    id: "administration",
    label: "ADMINISTRATION",
    items: [
      {
        label: "User Management",
        path: "/admin/users",
        icon: Users,
        allowedRoles: ["ADMIN"],
      },
      {
        label: "Support Teams",
        path: "/admin/teams",
        icon: UsersRound,
        allowedRoles: ["ADMIN"],
      },
      {
        label: "Categories",
        path: "/admin/categories",
        icon: Layers,
        allowedRoles: ["ADMIN"],
      },
      {
        label: "Audit Logs",
        path: "/admin/audit-logs",
        icon: History,
        allowedRoles: ["ADMIN"],
      },
      {
        label: "Reports",
        path: "/admin/reports",
        icon: BarChart3,
        allowedRoles: ["ADMIN"],
      },
    ],
  },
  {
    id: "account",
    label: "ACCOUNT",
    items: [
      {
        label: "Notifications",
        path: "/notifications",
        icon: Bell,
        allowedRoles: ["REQUESTER", "AGENT", "SUPERVISOR", "ADMIN"],
      },
      {
        label: "My Profile",
        path: "/profile",
        icon: User,
        allowedRoles: ["REQUESTER", "AGENT", "SUPERVISOR", "ADMIN"],
      },
    ],
  },
];

// Helper untuk memfilter grup & item berdasarkan array user.roles
export function getNavGroupsForRoles(userRoles = []) {
  const normalizedRoles = userRoles.map((r) => String(r).toUpperCase());

  return NAV_GROUPS.map((group) => ({
    ...group,
    items: group.items.filter((item) =>
      item.allowedRoles.some((role) => normalizedRoles.includes(role)),
    ),
  })).filter((group) => group.items.length > 0);
}
