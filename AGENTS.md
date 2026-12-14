# CashLog Development Rules

## 1. Primary Objective

CashLog is a detailed physical-cash recording tool. It is not a budgeting application or a replacement for accounting software.

Preserve original transaction details and denomination-level inventory. Do not add unrelated financial features.

## 2. Existing Behavior Is the Baseline

Do not redesign or simplify existing behavior unless explicitly requested.

In particular:
- KRW must remain a single combined wallet.
- Do not split KRW into CoinLog and BillLog.
- EUR uses separate CoinLog and BillLog ledgers.
- Do not introduce scrolling on the main denomination-entry screen.
- Preserve the existing denomination-button interaction and presets.
- Preserve intentional deletion safeguards.
- Preserve the existing positive/negative color convention and button placement.
- Do not automatically merge separate transactions.

## 3. Inventory Rules

- Expense transactions subtract inventory.
- Income transactions add inventory.
- An expense exceeding available inventory must show a warning.
- The warning must NOT block saving.
- Negative inventory is allowed.
- Income must not trigger an insufficient-inventory warning.
- ADJUSTMENT represents an intentional change to the starting inventory. It is not an error-correction mechanism.
- Currency and wallet inventory must remain independent.

## 4. Transaction Rules

A banknote-to-coin exchange is recorded as two independent transactions:
- One expense in the banknote ledger.
- One income in the coin ledger.

Do not combine, link, or automatically reconcile these transactions.

## 5. Architecture

Keep source files organized by major responsibility.

- CashCatalog: currency, wallet, and denomination definitions.
- CashTransaction: persistent transaction model.
- WalletRepository: inventory calculation and transaction rules.
- Database files: database schema, DAO, converters, and migrations.
- CashLogViewModel: screen state and user actions.
- Screen files: UI layout and presentation.
- SettingsRepository: wallet-specific presets.
- ExportUtils: data export.

Avoid excessive fragmentation into tiny files or functions. Keep related functions together in their responsible file.

## 6. Change Scope

For each task:
1. Inspect the relevant existing source before editing.
2. Identify the exact files that need modification.
3. Avoid unrelated refactoring.
4. Do not rename or remove existing public functions without necessity.
5. Do not change database semantics without an explicit migration plan.
6. Keep the change as small as possible.

Before finishing, report:
- Files changed.
- Existing behavior preserved.
- New behavior added.
- Database migration effects.
- Build and test results.
- Any unverified assumptions.

Never claim that a build or test passed unless it was actually executed.
