import { Headset } from "lucide-react";
import { cn } from "@/lib/utils";
import { Outlet } from "react-router";

export function AuthLayout({ className }) {
  return (
    <div
      className={cn(
        "grid min-h-screen w-full lg:grid-cols-[440px_1fr] xl:grid-cols-[500px_1fr]",
        className,
      )}
    >
      {/* Panel Kiri: Branding (Desktop) */}
      <aside className="hidden flex-col justify-between bg-sidebar p-10 text-white lg:flex">
        {/* Logo */}
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary text-white">
            <Headset className="h-5 w-5" aria-hidden="true" />
          </div>
          <span className="text-lg font-semibold tracking-tight">KodaDesk</span>
        </div>

        {/* Hero Copy */}
        <div className="flex flex-col gap-4">
          <p className="text-[11px] font-semibold tracking-widest text-slate-300 uppercase">
            Internal Service Desk
          </p>
          <h1 className="text-4xl font-semibold leading-tight tracking-tight text-white">
            Support that
            <br />
            keeps work moving.
          </h1>
          <p className="max-w-xs text-sm leading-relaxed text-slate-300">
            Submit requests, follow their progress, and connect with your
            support team in one place.
          </p>
          <span className="mt-1 h-0.5 w-10 bg-primary" aria-hidden="true" />
        </div>

        {/* Footer */}
        <p className="text-[11px] font-medium tracking-widest text-slate-400 uppercase">
          KodaDesk / Employee Workspace
        </p>
      </aside>

      {/* Panel Kanan: Form Container */}
      <div className="flex flex-col items-center justify-center bg-background p-workspace-mobile lg:p-workspace">
        {/* Logo ringkas khusus mobile */}
        <div className="mb-6 flex items-center gap-2.5 lg:hidden">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary text-white">
            <Headset className="h-4 w-4" aria-hidden="true" />
          </div>
          <span className="text-lg font-semibold text-text-primary">
            KodaDesk
          </span>
        </div>
        <main className="w-full max-w-110">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
