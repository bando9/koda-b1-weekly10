import { ArrowUp } from "lucide-react";
import { cn } from "@/lib/utils";
import { AppButton } from "./AppButton";

export function TicketStateCard({
  headerLabel = "TICKET",
  showSortIcon = true,
  state = "data", // "data" | "loading" | "empty" | "no-results" | "error"
  title,
  description,
  actionLabel,
  onAction,
  className,
  children,
  ...props
}) {
  return (
    <div
      className={cn(
        "flex flex-col gap-3 rounded-xl border border-[#E2E8F0] bg-white p-3.5 text-sm",
        className,
      )}
      {...props}
    >
      {/* Header strip seperti di Feedback.png */}
      <div className="flex items-center gap-1.5 rounded-md bg-[#F4F6FA] px-2.5 py-1.5 text-[11px] font-semibold tracking-wider text-[#64748B] uppercase">
        <span>{headerLabel}</span>
        {showSortIcon && (
          <ArrowUp className="h-3 w-3 shrink-0" aria-hidden="true" />
        )}
      </div>

      {/* Konten berdasarkan state */}
      <div className="flex flex-col gap-2 px-0.5 pb-0.5">
        {state === "loading" && (
          <div
            className="flex animate-pulse flex-col gap-2 py-0.5"
            aria-busy="true"
          >
            <div className="h-2.5 w-full rounded-full bg-[#E2E8F0]" />
            <div className="h-2.5 w-4/5 rounded-full bg-[#E2E8F0]" />
            <div className="h-2.5 w-3/5 rounded-full bg-[#E2E8F0]" />
          </div>
        )}

        {state === "data" &&
          (children || (
            <>
              <p className="font-semibold leading-snug text-[#192B4C]">
                {title}
              </p>
              {description && (
                <p className="text-xs leading-relaxed text-[#64748B]">
                  {description}
                </p>
              )}
            </>
          ))}

        {state === "empty" && (
          <>
            <p className="font-semibold text-[#192B4C]">
              {title || "No tickets yet"}
            </p>
            <p className="text-xs leading-relaxed text-[#64748B]">
              {description || "New ticket requests will appear here."}
            </p>
            {(actionLabel || onAction) && (
              <div className="pt-1">
                <AppButton variant="secondary" size="sm" onClick={onAction}>
                  {actionLabel || "Create Ticket"}
                </AppButton>
              </div>
            )}
          </>
        )}

        {state === "no-results" && (
          <>
            <p className="font-semibold text-[#192B4C]">
              {title || "No matching tickets"}
            </p>
            <p className="text-xs leading-relaxed text-[#64748B]">
              {description || "Clear filters or try a different search."}
            </p>
            {(actionLabel || onAction) && (
              <div className="pt-1">
                <AppButton
                  variant="ghost"
                  size="sm"
                  onClick={onAction}
                  className="px-0 hover:bg-transparent hover:underline"
                >
                  {actionLabel || "Clear Filters"}
                </AppButton>
              </div>
            )}
          </>
        )}

        {state === "error" && (
          <>
            <p className="font-semibold text-[#B91C1C]">
              {title || "Couldn’t load tickets"}
            </p>
            <p className="text-xs leading-relaxed text-[#64748B]">
              {description || "Check your connection and try again."}
            </p>
            {(actionLabel || onAction) && (
              <div className="pt-1">
                <AppButton variant="secondary" size="sm" onClick={onAction}>
                  {actionLabel || "Retry"}
                </AppButton>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}
