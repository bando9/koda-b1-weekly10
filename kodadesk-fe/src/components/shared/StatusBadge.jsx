import { Badge } from "@/components/ui/badge";
import { cn } from "@/lib/utils";

// Mapping warna menggunakan palet bawaan Tailwind CSS
const TONE_STYLES = {
  blue: {
    container: "bg-blue-100 text-blue-700 hover:bg-blue-100",
    dot: "bg-blue-600",
  },
  indigo: {
    container: "bg-indigo-100 text-indigo-700 hover:bg-indigo-100",
    dot: "bg-indigo-600",
  },
  amber: {
    container: "bg-amber-100 text-amber-800 hover:bg-amber-100",
    dot: "bg-amber-700",
  },
  green: {
    container: "bg-green-100 text-green-800 hover:bg-green-100",
    dot: "bg-green-700",
  },
  slate: {
    container: "bg-slate-200/80 text-slate-700 hover:bg-slate-200/80",
    dot: "bg-slate-600",
  },
  red: {
    container: "bg-red-100 text-red-700 hover:bg-red-100",
    dot: "bg-red-600",
  },
};

// Mapping otomatis untuk status, approval, priority, & aktifitas di KodaDesk
const STATUS_CONFIG = {
  // Ticket Status
  OPEN: { label: "Open", tone: "blue" },
  IN_PROGRESS: { label: "In Progress", tone: "indigo" },
  ON_HOLD: { label: "On Hold", tone: "amber" },
  RESOLVED: { label: "Resolved", tone: "green" },
  CLOSED: { label: "Closed", tone: "slate" },
  CANCELLED: { label: "Cancelled", tone: "red" },

  // Approval Status
  AWAITING_APPROVAL: { label: "Awaiting Approval", tone: "amber" },
  APPROVED: { label: "Approved", tone: "green" },
  REJECTED: { label: "Rejected", tone: "red" },
  NOT_REQUIRED: { label: "Not Required", tone: "slate" },

  // Priority
  HIGH: { label: "High", tone: "amber" },
  MEDIUM: { label: "Medium", tone: "blue" },
  LOW: { label: "Low", tone: "slate" },

  // General
  ACTIVE: { label: "Active", tone: "green" },
  INACTIVE: { label: "Inactive", tone: "slate" },
  STATUS: { label: "Status", tone: "indigo" },
};

export function StatusBadge({
  status,
  label,
  tone,
  showDot = true,
  className,
  ...props
}) {
  // Normalisasi key dari backend (misal "In Progress" / "in_progress" -> "IN_PROGRESS")
  const normalizedKey =
    typeof status === "string"
      ? status
          .trim()
          .toUpperCase()
          .replace(/[\s-]+/g, "_")
      : "";

  const config = STATUS_CONFIG[normalizedKey];

  const finalLabel = label || config?.label || status || "Unknown";
  const finalTone = tone || config?.tone || "slate";
  const styles = TONE_STYLES[finalTone] || TONE_STYLES.slate;

  return (
    <Badge
      variant="secondary"
      className={cn(
        "inline-flex items-center gap-1.5 rounded-full border-transparent px-2.5 py-0.5 text-xs font-medium whitespace-nowrap shadow-none",
        styles.container,
        className,
      )}
      {...props}
    >
      {showDot && (
        <span
          className={cn("h-1.5 w-1.5 shrink-0 rounded-full", styles.dot)}
          aria-hidden="true"
        />
      )}
      {finalLabel}
    </Badge>
  );
}
