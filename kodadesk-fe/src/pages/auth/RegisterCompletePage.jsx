import { useNavigate } from "react-router";
import { Headset } from "lucide-react";
import { Card } from "@/components/ui/card";
import { AppButton } from "@/components/shared/AppButton";

export function RegisterCompletePage() {
  const navigate = useNavigate();

  return (
    <div className="flex min-h-screen w-full items-center justify-center bg-background p-4">
      <Card className="flex w-full max-w-110 flex-col items-start rounded-surface border border-border bg-surface p-8 shadow-none">
        {/* Brand Logo */}
        <div className="mb-6 flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary text-white">
            <Headset className="h-5 w-5" aria-hidden="true" />
          </div>
          <span className="text-lg font-semibold tracking-tight text-text-primary">
            KodaDesk
          </span>
        </div>

        {/* Status Eyebrow */}
        <span className="text-xs font-semibold tracking-wider text-primary uppercase">
          Account Created
        </span>

        {/* Heading & Description */}
        <h1 className="mt-2 text-page-heading text-text-primary">
          Registration Complete
        </h1>
        <p className="mt-2 text-body text-text-secondary">
          Your Requester account is ready. Sign in to continue.
        </p>

        {/* Action Button */}
        <div className="mt-6">
          <AppButton
            type="button"
            variant="primary"
            onClick={() => navigate("/login")}
          >
            Back to Sign In
          </AppButton>
        </div>
      </Card>
    </div>
  );
}
