import { useRef, useState } from "react";
import { useNavigate } from "react-router";
import { ChevronDown, Upload } from "lucide-react";
import { Card } from "@/components/ui/card";

import { cn } from "@/lib/utils";
import { FormField } from "@/components/shared/FormField";
import { StatusBanner } from "@/components/shared/StatusBanner";
import { AppButton } from "@/components/shared/AppButton";
import { AttachmentItem } from "@/components/shared/AttachmentItem";

const TICKET_TYPES = [
  "Incident",
  "Access Request",
  "Asset Request",
  "Service Request",
];

const CATEGORIES = [
  { label: "Hardware Repair", team: "IT Support" },
  { label: "Access Request", team: "IT Support" },
  { label: "Asset Request", team: "IT Support" },
  { label: "Software Issue", team: "IT Support" },
];

const PRIORITIES = ["Low", "Medium", "High"];

const ALLOWED_TYPES = ["image/jpeg", "image/png", "application/pdf"];
const MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB

function formatFileSize(bytes) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

export function CreateTicketPage() {
  const navigate = useNavigate();
  const fileInputRef = useRef(null);

  const [form, setForm] = useState({
    title: "",
    ticketType: "Incident",
    category: "Hardware Repair",
    priority: "High",
    description: "",
  });
  const [files, setFiles] = useState([]);
  const [isDragging, setIsDragging] = useState(false);
  const [errors, setErrors] = useState({});
  const [fileError, setFileError] = useState("");
  const [apiError, setApiError] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Support Team otomatis mengikuti Category yang dipilih
  const selectedCategory = CATEGORIES.find((c) => c.label === form.category);
  const supportTeam = selectedCategory?.team || "IT Support";

  const handleChange = (field) => (e) => {
    setForm((prev) => ({ ...prev, [field]: e.target.value }));
    if (errors[field]) {
      setErrors((prev) => ({ ...prev, [field]: "" }));
    }
    if (apiError) setApiError("");
  };

  const addFiles = (incomingFiles) => {
    setFileError("");
    const valid = [];

    for (const file of Array.from(incomingFiles)) {
      if (!ALLOWED_TYPES.includes(file.type)) {
        setFileError("Only JPG, JPEG, PNG, or PDF files are allowed.");
        continue;
      }
      if (file.size > MAX_FILE_SIZE) {
        setFileError(`"${file.name}" exceeds the 5 MB limit.`);
        continue;
      }
      valid.push(file);
    }

    if (valid.length > 0) {
      setFiles((prev) => [...prev, ...valid]);
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    setIsDragging(false);
    if (e.dataTransfer.files?.length) {
      addFiles(e.dataTransfer.files);
    }
  };

  const handleRemoveFile = (index) => {
    setFiles((prev) => prev.filter((_, i) => i !== index));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const nextErrors = {};
    if (!form.title.trim()) nextErrors.title = "Title / Subject is required.";
    if (!form.description.trim()) {
      nextErrors.description = "Description is required.";
    }

    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors);
      return;
    }

    setIsSubmitting(true);
    setApiError("");

    try {
      // TODO: Ganti dengan FormData POST /api/tickets ke backend Spring Boot
      await new Promise((resolve) => setTimeout(resolve, 600));
      navigate("/my-tickets");
    } catch (err) {
      setApiError(err?.message || "Failed to submit ticket. Please try again.");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="flex flex-col gap-6">
      {/* Page Header */}
      <div className="flex flex-col gap-1">
        <h1 className="text-page-heading text-text-primary">Create Ticket</h1>
        <p className="text-body text-text-secondary">
          Tell us what you need so we can route your request to the right team.
        </p>
      </div>

      {/* Main 2-column layout */}
      <form
        onSubmit={handleSubmit}
        className="grid items-start gap-6 lg:grid-cols-[1fr_340px]"
        noValidate
      >
        {/* Left Card: Request details */}
        <Card className="flex flex-col gap-5 rounded-surface border border-border bg-surface p-6 shadow-none">
          <h2 className="text-section-heading text-text-primary">
            Request details
          </h2>

          {apiError && (
            <StatusBanner variant="error" className="flex w-full">
              {apiError}
            </StatusBanner>
          )}

          <FormField
            id="title"
            label="Title / Subject"
            type="text"
            placeholder="Laptop tidak menyala"
            value={form.title}
            onChange={handleChange("title")}
            error={errors.title}
            required
          />

          {/* Ticket Type & Category */}
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="flex flex-col gap-1.5">
              <label
                htmlFor="ticketType"
                className="text-label font-medium text-text-primary"
              >
                Ticket Type <span className="text-red-600">*</span>
              </label>
              <div className="relative">
                <select
                  id="ticketType"
                  value={form.ticketType}
                  onChange={handleChange("ticketType")}
                  className="h-11 w-full appearance-none rounded-control border border-border bg-surface px-3.5 pr-9 text-sm text-text-primary outline-none transition-colors focus:border-primary"
                >
                  {TICKET_TYPES.map((type) => (
                    <option key={type} value={type}>
                      {type}
                    </option>
                  ))}
                </select>
                <ChevronDown
                  className="pointer-events-none absolute top-1/2 right-3 h-4 w-4 -translate-y-1/2 text-text-secondary"
                  aria-hidden="true"
                />
              </div>
            </div>

            <div className="flex flex-col gap-1.5">
              <label
                htmlFor="category"
                className="text-label font-medium text-text-primary"
              >
                Category <span className="text-red-600">*</span>
              </label>
              <div className="relative">
                <select
                  id="category"
                  value={form.category}
                  onChange={handleChange("category")}
                  className="h-11 w-full appearance-none rounded-control border border-border bg-surface px-3.5 pr-9 text-sm text-text-primary outline-none transition-colors focus:border-primary"
                >
                  {CATEGORIES.map((cat) => (
                    <option key={cat.label} value={cat.label}>
                      {cat.label}
                    </option>
                  ))}
                </select>
                <ChevronDown
                  className="pointer-events-none absolute top-1/2 right-3 h-4 w-4 -translate-y-1/2 text-text-secondary"
                  aria-hidden="true"
                />
              </div>
            </div>
          </div>

          {/* Priority & Support Team (read-only) */}
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="flex flex-col gap-1.5">
              <label
                htmlFor="priority"
                className="text-label font-medium text-text-primary"
              >
                Priority <span className="text-red-600">*</span>
              </label>
              <div className="relative">
                <select
                  id="priority"
                  value={form.priority}
                  onChange={handleChange("priority")}
                  className="h-11 w-full appearance-none rounded-control border border-border bg-surface px-3.5 pr-9 text-sm text-text-primary outline-none transition-colors focus:border-primary"
                >
                  {PRIORITIES.map((priority) => (
                    <option key={priority} value={priority}>
                      {priority}
                    </option>
                  ))}
                </select>
                <ChevronDown
                  className="pointer-events-none absolute top-1/2 right-3 h-4 w-4 -translate-y-1/2 text-text-secondary"
                  aria-hidden="true"
                />
              </div>
            </div>

            <div className="flex flex-col gap-1.5">
              <label
                htmlFor="supportTeam"
                className="text-label font-medium text-text-primary"
              >
                Support Team
              </label>
              <input
                id="supportTeam"
                type="text"
                value={supportTeam}
                readOnly
                disabled
                className="h-11 w-full cursor-not-allowed rounded-control border border-border bg-background px-3.5 text-sm text-text-secondary outline-none"
              />
            </div>
          </div>

          {/* Description */}
          <div className="flex flex-col gap-1.5">
            <label
              htmlFor="description"
              className="text-label font-medium text-text-primary"
            >
              Description <span className="text-red-600">*</span>
            </label>
            <textarea
              id="description"
              rows={4}
              placeholder="Laptop tidak menyala saat tombol daya ditekan."
              value={form.description}
              onChange={handleChange("description")}
              className={cn(
                "w-full resize-y rounded-control border bg-surface px-3.5 py-2.5 text-sm text-text-primary outline-none transition-colors placeholder:text-text-secondary focus:border-primary",
                errors.description ? "border-red-500" : "border-border",
              )}
            />
            {errors.description && (
              <p className="text-xs text-red-600">{errors.description}</p>
            )}
          </div>

          {/* Action Buttons */}
          <div className="flex items-center justify-end gap-3 pt-2">
            <AppButton
              type="button"
              variant="secondary"
              onClick={() => navigate(-1)}
            >
              Cancel
            </AppButton>
            <AppButton type="submit" variant="primary" isLoading={isSubmitting}>
              Submit Ticket
            </AppButton>
          </div>
        </Card>

        {/* Right Card: Attachments & Info */}
        <Card className="flex flex-col gap-5 rounded-surface border border-border bg-surface p-6 shadow-none">
          <div className="flex flex-col gap-1.5">
            <h2 className="text-section-heading text-text-primary">
              Attachments
            </h2>
            <p className="text-xs leading-relaxed text-text-secondary">
              Optional · JPG, JPEG, PNG or PDF. Maximum 5 MB per file.
            </p>
          </div>

          {/* Dropzone */}
          <div
            onDragOver={(e) => {
              e.preventDefault();
              setIsDragging(true);
            }}
            onDragLeave={() => setIsDragging(false)}
            onDrop={handleDrop}
            className={cn(
              "flex flex-col items-center justify-center gap-3 rounded-xl border border-dashed px-4 py-8 text-center transition-colors",
              isDragging
                ? "border-primary bg-primary-soft/50"
                : "border-border bg-background/40",
            )}
          >
            <Upload className="h-6 w-6 text-primary" aria-hidden="true" />
            <p className="text-sm font-medium text-text-primary">
              Drag and drop files here
            </p>
            <AppButton
              type="button"
              variant="secondary"
              size="sm"
              onClick={() => fileInputRef.current?.click()}
            >
              Browse Files
            </AppButton>
            <input
              ref={fileInputRef}
              type="file"
              accept=".jpg,.jpeg,.png,.pdf"
              multiple
              className="hidden"
              onChange={(e) => {
                if (e.target.files?.length) addFiles(e.target.files);
                e.target.value = "";
              }}
            />
          </div>

          {fileError && (
            <StatusBanner variant="error" className="flex w-full text-xs">
              {fileError}
            </StatusBanner>
          )}

          {/* Selected Files Preview */}
          {files.length > 0 && (
            <div className="flex flex-col gap-2">
              {files.map((file, idx) => (
                <AttachmentItem
                  key={`${file.name}-${idx}`}
                  fileName={file.name}
                  fileSize={formatFileSize(file.size)}
                  onRemove={() => handleRemoveFile(idx)}
                />
              ))}
            </div>
          )}

          <div className="flex flex-col gap-1.5 border-t border-border pt-4">
            <h3 className="text-sm font-semibold text-text-primary">
              What happens next?
            </h3>
            <p className="text-xs leading-relaxed text-text-secondary">
              {supportTeam} receives the ticket. You’ll see updates in My
              Tickets and Notifications.
            </p>
          </div>
        </Card>
      </form>
    </div>
  );
}
