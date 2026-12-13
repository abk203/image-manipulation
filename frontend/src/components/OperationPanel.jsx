const GROUPS = [
  ['color', 'Colour'],
  ['tone', 'Tone'],
  ['filter', 'Filters'],
  ['geometry', 'Size and orientation'],
  ['analysis', 'Analysis'],
];

function title(name) {
  const s = name.replace(/-/g, ' ');
  return s.charAt(0).toUpperCase() + s.slice(1);
}

export default function OperationPanel({
  operations, operation, params, onChoose, onParam,
  maskCandidates, maskId, onMask, onSave, saving, disabled,
}) {
  return (
    <aside className="panel" aria-label="Edit">
      <label className="field">
        Operation
        <select value={operation?.name ?? ''} onChange={(e) => onChoose(e.target.value)} disabled={disabled}>
          <option value="" disabled>Choose an operation</option>
          {GROUPS.map(([key, label]) => (
            <optgroup key={key} label={label}>
              {operations.filter((o) => o.category === key).map((o) => (
                <option key={o.name} value={o.name}>{title(o.name)}</option>
              ))}
            </optgroup>
          ))}
        </select>
      </label>

      {operation && (
        <>
          <p className="muted">{operation.description}</p>

          {operation.params.map((p) => (
            <label key={p.name} className="field">
              <span className="field-row">
                {p.label}
                <output>{Number(params[p.name] ?? p.defaultValue).toFixed(p.step < 1 ? 2 : 0)}</output>
              </span>
              <input type="range" min={p.min} max={p.max} step={p.step}
                     value={params[p.name] ?? p.defaultValue}
                     onChange={(e) => onParam(p.name, Number(e.target.value))} />
            </label>
          ))}

          {operation.preservesDimensions && (
            <label className="field">
              Apply only inside a mask
              <select value={maskId} onChange={(e) => onMask(e.target.value)}>
                <option value="">Whole image</option>
                {maskCandidates.map((m) => <option key={m.imageId} value={m.imageId}>{m.name}</option>)}
              </select>
              <span className="muted small">
                {maskCandidates.length
                  ? 'Dark areas of the mask get the edit; light areas stay as they are.'
                  : 'Upload a black-and-white image of the same size to use it as a mask.'}
              </span>
            </label>
          )}

          <button className="primary" onClick={onSave} disabled={saving}>
            {saving ? 'Saving…' : 'Save as new image'}
          </button>
          <p className="muted small">Your original stays untouched.</p>
        </>
      )}
    </aside>
  );
}
