import type { InputHTMLAttributes } from "react";

type TextFieldProps = {
  label: string;
  name: string;
  value: string;
  onChange: (value: string) => void;
  error?: string;
  helper?: string;
} & Omit<InputHTMLAttributes<HTMLInputElement>, "value" | "onChange" | "name">;

const TextField = ({
  label,
  name,
  value,
  onChange,
  error,
  helper,
  ...rest
}: TextFieldProps) => {
  return (
    <label className="field" htmlFor={name}>
      <span className="field-label">{label}</span>
      <input
        id={name}
        name={name}
        className={`field-input${error ? " has-error" : ""}`}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        {...rest}
      />
      {helper && !error && <span className="field-helper">{helper}</span>}
      {error && <span className="field-error">{error}</span>}
    </label>
  );
};

export default TextField;
