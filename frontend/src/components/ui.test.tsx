import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { Badge, Empty } from "./ui";
describe("ui", () => {
  it("renders status badge", () => {
    render(<Badge tone="green">Concluída</Badge>);
    expect(screen.getByText("Concluída")).toBeInTheDocument();
  });
  it("renders empty state", () => {
    render(<Empty icon={<span>!</span>} title="Vazio" text="Sem dados" />);
    expect(screen.getByText("Sem dados")).toBeVisible();
  });
});
