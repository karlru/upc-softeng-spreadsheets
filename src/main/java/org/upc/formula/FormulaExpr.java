package org.upc.formula;

// TODO: turn this into a sealed interface implemented by one record per node type
//  (NumberLiteral, CellReference, RangeReference, UnaryOperation, BinaryOperation,
//  FunctionCall), with collectDependencies(Set<CellCoordinate>) for the dependency graph and
//  circular-dependency checks, and evaluate(CellValueResolver) for computing the value and
//  reporting problems with the CellValueException subclasses. For now it is only the value
//  FormulaContent holds, so the formula is parsed once instead of on every read.

public interface FormulaExpr {}
