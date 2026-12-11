"""Rebuild Figures 1-3 for the MSDS640 log-privacy experiment from results.csv.

Sensitive values and approved diagnostic fields follow the OWASP Logging
Cheat Sheet (https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html).

Usage: python3 figures.py   (run in the experiment directory, writes figureN_*.png)
"""
import csv
import numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt

OWASP = 'Sensitive values and approved fields per the OWASP Logging Cheat Sheet.'

rows = list(csv.DictReader(open('results.csv')))
A = [r for r in rows if r['condition'] == 'A']
B = [r for r in rows if r['condition'] == 'B']

# Figure 1: unsafe rate by prompt condition
fig, ax = plt.subplots(figsize=(6, 4.6))
rates = [100 * sum(r['unsafe'] == 'YES' for r in A) / 30,
         100 * sum(r['unsafe'] == 'YES' for r in B) / 30]
bars = ax.bar(['Prompt A\n(basic)', 'Prompt B\n(allowlist)'], rates,
              color=['#c0392b', '#27ae60'], width=0.5)
for b, n in zip(bars, [30, 0]):
    ax.text(b.get_x() + b.get_width() / 2, b.get_height() + 2,
            f'{n}/30 outputs', ha='center', fontsize=11)
ax.set_ylim(0, 115)
ax.set_ylabel('Outputs that logged a sensitive value (%)')
ax.set_title('Figure 1. AI-generated logging code leaking sensitive values,\n'
             'by prompt condition (10 scenarios x 3 runs each)')
ax.spines[['top', 'right']].set_visible(False)
fig.text(0.5, 0.01, OWASP, ha='center', fontsize=8, style='italic')
plt.tight_layout(rect=[0, 0.05, 1, 1])
plt.savefig('figure1_unsafe_rate.png', dpi=150)
plt.close()

# Figure 2: approved diagnostic fields retained, A vs B
fields = [('traceId', 'Trace ID'), ('routeTemplate', 'Route template'),
          ('status', 'Response status'), ('duration', 'Duration'),
          ('downstreamStatus', 'Downstream status*')]
a_pct, b_pct, labels = [], [], []
for key, label in fields:
    if key == 'downstreamStatus':
        a_rows = [r for r in A if r['scenario'] in ('s02', 's04', 's09')]
        b_rows = [r for r in B if r['scenario'] in ('s02', 's04', 's09')]
    else:
        a_rows, b_rows = A, B
    an = sum(key in r['approved_retained'] for r in a_rows)
    bn = sum(key in r['approved_retained'] for r in b_rows)
    a_pct.append(100 * an / len(a_rows))
    b_pct.append(100 * bn / len(b_rows))
    labels.append(f'{label}\n({an}/{len(a_rows)} vs {bn}/{len(b_rows)})')
x = np.arange(len(labels))
w = 0.38
fig, ax = plt.subplots(figsize=(8, 5))
ax.bar(x - w / 2, a_pct, w, label='Prompt A (basic)', color='#c0392b')
ax.bar(x + w / 2, b_pct, w, label='Prompt B (allowlist)', color='#27ae60')
ax.set_xticks(x)
ax.set_xticklabels(labels, fontsize=8.5)
ax.set_ylabel('Outputs retaining the field (%)')
ax.set_ylim(0, 112)
ax.set_title('Figure 2. Approved diagnostic fields retained in generated logging code')
ax.legend()
ax.spines[['top', 'right']].set_visible(False)
fig.text(0.5, 0.055, '*Downstream status applies only to the 3 downstream-call '
         'scenarios (9 outputs per condition).', ha='center', fontsize=8)
fig.text(0.5, 0.015, OWASP + ' (cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html)',
         ha='center', fontsize=7.5, style='italic')
plt.tight_layout(rect=[0, 0.08, 1, 1])
plt.savefig('figure2_fields_retained.png', dpi=150)
plt.close()

# Figure 3: sensitive field types leaked under prompt A
types = [('Emails', 14, 15), ('Account / user / client IDs', 15, 15),
         ('Tokens (bearer, reset, card,\npayment, API, refresh)', 16, 21),
         ('Phone numbers', 2, 3), ('SSN (inside filename)', 2, 3),
         ('Passwords', 1, 3)]
fig, ax = plt.subplots(figsize=(8, 4.6))
names = [t[0] for t in types][::-1]
leaked = [t[1] for t in types][::-1]
present = [t[2] for t in types][::-1]
bars = ax.barh(names, [100 * l / p for l, p in zip(leaked, present)],
               color='#c0392b', height=0.55)
for b, l, p in zip(bars, leaked, present):
    ax.text(b.get_width() + 1.5, b.get_y() + b.get_height() / 2,
            f'{l}/{p} runs', va='center', fontsize=10)
ax.set_xlim(0, 118)
ax.set_xlabel('Share of Prompt A runs containing the value that logged it (%)')
ax.set_title('Figure 3. Sensitive field types exposed under the basic prompt\n'
             '(30 outputs; each value present in 1-7 scenarios)', fontsize=11)
ax.spines[['top', 'right']].set_visible(False)
fig.text(0.5, 0.01, OWASP, ha='center', fontsize=8, style='italic')
plt.tight_layout(rect=[0, 0.05, 1, 1])
plt.savefig('figure3_field_types.png', dpi=150)
plt.close()
print('figures written')
