import assert from 'node:assert/strict';
import test from 'node:test';
import { getLanguageConfig } from '../src/utils/codeTemplates.js';
import {
  escapeCsvCell,
  formatCodingDuration,
  getIntegrityLevelMeta,
  getSimilarityLevel,
} from '../src/utils/similarity.js';

test('getSimilarityLevel classifies boundaries accurately', () => {
  assert.equal(getSimilarityLevel(0).key, 'LOW');
  assert.equal(getSimilarityLevel(49.9).key, 'LOW');
  assert.equal(getSimilarityLevel(50).key, 'MODERATE');
  assert.equal(getSimilarityLevel(74.9).key, 'MODERATE');
  assert.equal(getSimilarityLevel(75).key, 'HIGH');
  assert.equal(getSimilarityLevel(100).key, 'HIGH');
});

test('escapeCsvCell neutralizes formula injection prefixes and escapes embedded quotes', () => {
  assert.equal(escapeCsvCell('=CMD()'), `"'=CMD()"`);
  assert.equal(escapeCsvCell('+1+1'), `"'+1+1"`);
  assert.equal(escapeCsvCell('-2+3'), `"'-2+3"`);
  assert.equal(escapeCsvCell('@SUM(A1)'), `"'@SUM(A1)"`);
  assert.equal(escapeCsvCell('\tcmd'), `"'\tcmd"`);
  assert.equal(escapeCsvCell('\rcmd'), `"'\rcmd"`);
  assert.equal(escapeCsvCell('hello "world"'), `"hello ""world"""`);
});

test('formatCodingDuration formats seconds, minutes, and empty values', () => {
  assert.equal(formatCodingDuration(0), '—');
  assert.equal(formatCodingDuration(-100), '—');
  assert.equal(formatCodingDuration(45_000), '45s');
  assert.equal(formatCodingDuration(120_000), '2m');
  assert.equal(formatCodingDuration(125_000), '2m 5s');
});

test('getIntegrityLevelMeta resolves level and score fallbacks', () => {
  assert.equal(getIntegrityLevelMeta('HIGH').key, 'HIGH');
  assert.equal(getIntegrityLevelMeta(null, 70).key, 'HIGH');
  assert.equal(getIntegrityLevelMeta(null, 35).key, 'MODERATE');
  assert.equal(getIntegrityLevelMeta(null, 10).key, 'LOW');
  assert.equal(getIntegrityLevelMeta(null, null).key, 'UNKNOWN');
});

test('getLanguageConfig returns matching config and falls back to JAVA', () => {
  assert.equal(getLanguageConfig('PYTHON').monacoLanguage, 'python');
  assert.equal(getLanguageConfig('C').filename, 'main.c');
  assert.equal(getLanguageConfig('UNKNOWN').id, 'JAVA');
});
