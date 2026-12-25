import { Loader2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

// Mapping variant mengikuti token warna KodaDesk & Tailwind
const VARIANT_STYLES = {
  primary:
    "bg-[#244FC7] text-white hover:bg-[#1D3FA6] focus-visible:ring-2 focus-visible:ring-[#2563EB] focus-visible:ring-offset-2 disabled:bg-[#E2E8F0] disabled:text-[#64748B] disabled:opacity-100",
  secondary:
    "bg-white text-[#192B4C] border border-[#E2E8F0] hover:bg-[#F4F6FA] focus-visible:ring-2 focus-visible:ring-[#2563EB] focus-visible:ring-offset-2 disabled:bg-[#F4F6FA] disabled:text-[#94A3B8] disabled:opacity-100",
  ghost:
    "bg-transparent text-[#244FC7] hover:bg-[#EEF2FF] focus-visible:ring-2 focus-visible:ring-[#2563EB] focus-visible:ring-offset-2 disabled:text-[#94A3B8] disabled:bg-transparent disabled:opacity-100",
  destructive:
    "bg-[#B91C1C] text-white hover:bg-red-800 focus-visible:ring-2 focus-visible:ring-red-500 focus-visible:ring-offset-2 disabled:bg-red-100 disabled:text-red-400 disabled:opacity-100",
};

const SIZE_STYLES = {
  default: "min-h-[44px] px-5 py-2.5 text-sm font-medium",
  sm: "min-h-[36px] px-3.5 py-1.5 text-xs font-medium",
  lg: "min-h-[48px] px-6 py-3 text-base font-medium",
  icon: "h-[44px] w-[44px] p-0",
};

export function AppButton({
  children,
  variant = "primary",
  size = "default",
  isLoading = false,
  disabled = false,
  className,
  ...props
}) {
  return (
    <Button
      disabled={disabled || isLoading}
      className={cn(
        "inline-flex items-center justify-center gap-2 rounded-lg transition-colors cursor-pointer shadow-none",
        VARIANT_STYLES[variant] || VARIANT_STYLES.primary,
        SIZE_STYLES[size] || SIZE_STYLES.default,
        className,
      )}
      {...props}
    >
      {isLoading && (
        <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
      )}
      {children}
    </Button>
  );
}
