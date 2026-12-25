import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { cn } from "@/lib/utils";
import { Label } from "../ui/label";
import { Input } from "../ui/input";

// Base styling untuk mencocokkan semua state di Field.png & KodaDesk Design System
const FIELD_BASE_STYLE =
  "min-h-[44px] w-full rounded-lg border bg-white px-3.5 text-sm text-[#192B4C] placeholder:text-[#64748B] shadow-none transition-colors " +
  "border-[#E2E8F0] focus-visible:outline-none focus-visible:ring-0 focus-visible:border-[#2563EB] focus:border-[#2563EB] " +
  "disabled:bg-[#F4F6FA] disabled:text-[#64748B] disabled:border-[#E2E8F0] disabled:cursor-not-allowed disabled:opacity-100 " +
  "read-only:bg-[#F4F6FA] read-only:text-[#64748B] read-only:border-[#E2E8F0] read-only:cursor-default hover:cursor-pointer";

const ERROR_STYLE =
  "border-[#B91C1C] focus-visible:border-[#B91C1C] focus:border-[#B91C1C]";

export function FormField({
  id,
  label,
  type = "text", // "text" | "email" | "password" | "select"
  placeholder,
  value,
  onChange,
  onValueChange, // khusus untuk type="select"
  options = [], // array [{ value, label }] khusus type="select"
  error,
  disabled = false,
  readOnly = false,
  required = false,
  className,
  ...props
}) {
  const fieldId = id || label?.toLowerCase().replace(/\s+/g, "-");

  return (
    <div className={cn("flex w-full flex-col gap-1.5", className)}>
      {label && (
        <Label
          htmlFor={fieldId}
          className="text-xs font-medium text-text-primary"
        >
          {label}
          {required && <span className="ml-0.5 text-status-red">*</span>}
        </Label>
      )}

      {type === "select" ? (
        <Select
          value={value}
          onValueChange={onValueChange}
          disabled={disabled || readOnly}
          {...props}
        >
          <SelectTrigger
            id={fieldId}
            aria-invalid={Boolean(error)}
            className={cn(
              FIELD_BASE_STYLE,
              error && ERROR_STYLE,
              (disabled || readOnly) && "bg-background text-text-secondary",
            )}
          >
            <SelectValue
              placeholder={
                placeholder || `Select ${label?.toLowerCase() || "option"}`
              }
            />
          </SelectTrigger>
          <SelectContent className="rounded-lg border-border bg-white">
            {options.map((opt) => (
              <SelectItem
                key={opt.value}
                value={opt.value}
                className="cursor-pointer text-sm text-text-primary focus:bg-primary-soft focus:text-[#244FC7]"
              >
                {opt.label}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      ) : (
        <Input
          id={fieldId}
          type={type}
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          disabled={disabled}
          readOnly={readOnly}
          aria-invalid={Boolean(error)}
          className={cn(FIELD_BASE_STYLE, error && ERROR_STYLE)}
          {...props}
        />
      )}

      {error && (
        <p className="text-xs font-medium text-status-red" role="alert">
          {error}
        </p>
      )}
    </div>
  );
}
