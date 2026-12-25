import { AlertCircle, Check, Info } from "lucide-react";
import { cn } from "@/lib/utils";

const VARIANT_CONFIG = {
  info: {
    container: "bg-[#EEF2FF] text-[#244FC7]",
    icon: Info,
  },
  success: {
    container: "bg-[#DCFCE7] text-[#166534]",
    icon: Check,
  },
  warning: {
    container: "bg-[#FEF3C7] text-[#92400E]",
    icon: AlertCircle,
  },
  error: {
    container: "bg-[#FEE2E2] text-[#B91C1C]",
    icon: AlertCircle,
  },
};

export function StatusBanner({
  variant = "info", // "info" | "success" | "warning" | "error"
  children,
  className,
  ...props
}) {
  const config = VARIANT_CONFIG[variant] || VARIANT_CONFIG.info;
  const Icon = config.icon;

  return (
    <div
      role={variant === "error" || variant === "warning" ? "alert" : "status"}
      className={cn(
        "inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-medium",
        config.container,
        className,
      )}
      {...props}
    >
      <Icon className="h-4 w-4 shrink-0" aria-hidden="true" />
      <span>{children}</span>
    </div>
  );
}
