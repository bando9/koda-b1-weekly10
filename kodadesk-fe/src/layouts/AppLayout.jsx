import { useState } from "react";
import { Link, NavLink, Outlet, useLocation } from "react-router";
import { Bell, ChevronDown, Headset, LayoutGrid, Menu } from "lucide-react";
import { Sheet, SheetContent, SheetTrigger } from "@/components/ui/sheet";
import { getNavGroupsForRoles } from "@/config/navigation";
import { useAuth } from "@/contexts/AuthContext";
import { cn } from "@/lib/utils";

function getInitials(name = "") {
  return name
    .trim()
    .split(/\s+/)
    .slice(0, 1)
    .map((part) => part[0]?.toUpperCase() || "")
    .join("");
}

function formatRoleLabel(roles = []) {
  if (!roles.length) return "User";
  const map = {
    ADMIN: "Administrator",
    SUPERVISOR: "Supervisor",
    AGENT: "Agent",
    REQUESTER: "Requester",
  };
  return map[String(roles[0]).toUpperCase()] || roles[0];
}

function SidebarContent({ navGroups, user, onItemClick }) {
  const displayName = user?.fullName || user?.name || user?.username || "User";
  const roleLabel = formatRoleLabel(user?.roles);

  return (
    <div className="flex h-full flex-col bg-sidebar text-white pt-4">
      {/* Brand Logo */}
      <div className="flex h-topbar shrink-0 items-center gap-3 px-6">
        <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary text-white">
          <Headset className="h-5 w-5" aria-hidden="true" />
        </div>
        <span className="text-lg font-semibold tracking-tight">KodaDesk</span>
      </div>

      {/* Navigation Groups */}
      <nav className="flex flex-1 flex-col gap-6 overflow-y-auto px-4 py-4">
        {navGroups.map((group) => (
          <div key={group.id} className="flex flex-col gap-1.5">
            <p className="px-3 text-[10px] font-semibold tracking-widest text-slate-400 uppercase">
              {group.label}
            </p>
            <div className="flex flex-col gap-1">
              {group.items.map((item) => {
                const Icon = item.icon;
                return (
                  <NavLink
                    key={item.path}
                    to={item.path}
                    onClick={onItemClick}
                    className={({ isActive }) =>
                      cn(
                        "flex min-h-10 items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors",
                        isActive
                          ? "bg-white/15 text-white"
                          : "text-slate-300 hover:bg-white/10 hover:text-white",
                      )
                    }
                  >
                    <Icon className="h-4 w-4 shrink-0" aria-hidden="true" />
                    <span className="truncate">{item.label}</span>
                  </NavLink>
                );
              })}
            </div>
          </div>
        ))}
      </nav>

      {/* Bottom User Card */}
      <div className="border-t border-white/10 p-4">
        <Link
          to="/profile"
          onClick={onItemClick}
          className="flex items-center justify-between gap-3 rounded-lg bg-white/5 px-3 py-2.5 transition-colors hover:bg-white/10"
        >
          <div className="flex min-w-0 items-center gap-3">
            <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-primary-soft text-xs font-semibold text-text-primary">
              {getInitials(displayName)}
            </div>
            <div className="flex min-w-0 flex-col">
              <span className="truncate text-sm font-semibold text-white">
                {displayName}
              </span>
              <span className="truncate text-xs text-slate-400">
                {roleLabel}
              </span>
            </div>
          </div>
          <ChevronDown
            className="h-4 w-4 shrink-0 text-slate-400"
            aria-hidden="true"
          />
        </Link>
      </div>
    </div>
  );
}

export function AppLayout({ unreadCount = 0 }) {
  const { user } = useAuth();
  const location = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);

  const navGroups = getNavGroupsForRoles(user?.roles || []);
  const displayName = user?.fullName || user?.name || user?.username || "User";

  // Cari label halaman aktif untuk breadcrumb
  const allItems = navGroups.flatMap((g) =>
    g.items.map((item) => ({ ...item, groupLabel: g.label })),
  );
  const currentItem = allItems.find((item) =>
    location.pathname.startsWith(item.path),
  );
  const sectionLabel = currentItem?.groupLabel
    ? currentItem.groupLabel.charAt(0) +
      currentItem.groupLabel.slice(1).toLowerCase()
    : "Workspace";
  const pageLabel = currentItem?.label || "Dashboard";

  return (
    <div className="flex min-h-screen w-full bg-background">
      {/* Sidebar Desktop (248px) */}
      <aside className="hidden shrink-0 lg:sticky lg:top-0 lg:block lg:h-screen lg:w-sidebar">
        <SidebarContent navGroups={navGroups} user={user} />
      </aside>

      {/* Main Column */}
      <div className="flex min-w-0 flex-1 flex-col">
        {/* Topbar (64px) */}
        <header className="sticky top-0 z-20 flex h-topbar shrink-0 items-center justify-between gap-4 border-b border-border bg-surface px-4 lg:px-8">
          <div className="flex min-w-0 items-center gap-3">
            {/* Mobile Drawer Trigger */}
            <Sheet open={mobileOpen} onOpenChange={setMobileOpen}>
              <SheetTrigger
                type="button"
                aria-label="Open navigation menu"
                className="flex h-10 w-10 items-center justify-center rounded-lg border border-border text-text-primary hover:bg-background lg:hidden"
              >
                <Menu className="h-5 w-5" />
              </SheetTrigger>
              <SheetContent
                side="left"
                className="w-sidebar border-none bg-sidebar p-0"
              >
                <SidebarContent
                  navGroups={navGroups}
                  user={user}
                  onItemClick={() => setMobileOpen(false)}
                />
              </SheetContent>
            </Sheet>

            {/* Breadcrumb */}
            <div className="flex min-w-0 items-center gap-2 text-sm">
              <LayoutGrid
                className="hidden h-4 w-4 shrink-0 text-text-secondary sm:block"
                aria-hidden="true"
              />
              <span className="truncate text-text-secondary">
                {sectionLabel}
              </span>
              <span className="text-text-secondary">/</span>
              <span className="truncate font-semibold text-text-primary">
                {pageLabel}
              </span>
            </div>
          </div>

          {/* Right Actions: Notifications & Avatar */}
          <div className="flex shrink-0 items-center gap-3">
            <Link
              to="/notifications"
              className="relative flex h-9 items-center gap-1.5 rounded-lg border border-border bg-surface px-2.5 text-text-primary transition-colors hover:bg-background"
              aria-label="Notifications"
            >
              <Bell className="h-4 w-4" aria-hidden="true" />
              {unreadCount > 0 && (
                <span className="inline-flex h-5 min-w-5 items-center justify-center rounded-full bg-primary px-1.5 text-[11px] font-semibold text-white">
                  {unreadCount}
                </span>
              )}
            </Link>

            <Link
              to="/profile"
              className="flex h-9 w-9 items-center justify-center rounded-full bg-primary-soft text-xs font-semibold text-primary hover:bg-blue-100"
              title={displayName}
            >
              {getInitials(displayName)}
            </Link>
          </div>
        </header>

        {/* Workspace Content */}
        <main className="flex-1 p-workspace-mobile lg:p-workspace p-4">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
