type Props = React.ComponentProps<"input"> & { label: string };

export function Field({ label, ...input }: Props) {
  return (
    <label className="flex flex-col gap-1">
      {label}
      <input {...input} className="rounded-md border border-border-strong bg-surface p-2" />
    </label>
  );
}
