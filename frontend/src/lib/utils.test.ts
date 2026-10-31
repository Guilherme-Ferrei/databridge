import { describe, expect, it } from "vitest";
import { number } from "./utils";
describe("formatters", () => {
  it("formats numbers for pt-BR", () =>
    expect(number(12345)).toMatch(/12[.\s]345/));
});
