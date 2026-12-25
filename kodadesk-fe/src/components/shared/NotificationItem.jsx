import { cn } from "@/lib/utils";

export function NotificationItem({
  title,
  message,
  timestamp,
  isRead = false,
  onClick,
  className,
  ...props
}) {
  return (
    <div
      role={onClick ? "button" : undefined}
      tabIndex={onClick ? 0 : undefined}
      onClick={onClick}
      onKeyDown={(e) => {
        if (onClick && (e.key === "Enter" || e.key === " ")) {
          e.preventDefault();
          onClick();
        }
      }}
      className={cn(
        "flex flex-col gap-1.5 rounded-xl border border-[#E2E8F0] p-4 text-left transition-colors",
        isRead ? "bg-white" : "bg-[#EEF2FF]",
        onClick && "cursor-pointer hover:border-[#244FC7]/40",
        className,
      )}
      {...props}
    >
      {/* Status label */}
      <div className="flex items-center gap-1.5 text-[11px] font-semibold tracking-wider uppercase">
        {!isRead && (
          <span
            className="h-2 w-2 shrink-0 rounded-full bg-[#244FC7]"
            aria-hidden="true"
          />
        )}
        <span className={isRead ? "text-[#64748B]" : "text-[#244FC7]"}>
          {isRead ? "READ" : "UNREAD"}
        </span>
      </div>

      {/* Content */}
      <p className="text-sm font-semibold text-[#192B4C]">{title}</p>
      <p className="text-xs leading-relaxed text-[#64748B]">{message}</p>
      {timestamp && (
        <p className="pt-0.5 text-xs text-[#64748B]">{timestamp}</p>
      )}
    </div>
  );
}
