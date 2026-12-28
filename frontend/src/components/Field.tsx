import { inputStyle } from "@/components/styles";

type Props = React.ComponentProps<"input"> & { label: string };

export function Field({ label, ...input }: Props) {
  return (
    <label className="flex flex-col gap-1">
      {label}
      <input {...input} className={inputStyle} />
    </label>
  );
}
