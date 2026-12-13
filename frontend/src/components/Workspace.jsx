import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { api } from '../api.js';
import Gallery from './Gallery.jsx';
import Stage from './Stage.jsx';
import OperationPanel from './OperationPanel.jsx';

function defaultsFor(op) {
  return Object.fromEntries((op?.params ?? []).map((p) => [p.name, p.defaultValue]));
}

export default function Workspace({ user, onSignOut }) {
  const [operations, setOperations] = useState([]);
  const [images, setImages] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [opName, setOpName] = useState(null);
  const [params, setParams] = useState({});
  const [maskId, setMaskId] = useState('');
  const [previewUrl, setPreviewUrl] = useState(null);
  const [previewing, setPreviewing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const thumbs = useRef(new Map()); // imageId -> object URL; stored images never change
  const [, bump] = useState(0);

  const selected = images.find((i) => i.imageId === selectedId) ?? null;
  const operation = operations.find((o) => o.name === opName) ?? null;

  const pending = useRef(new Set());
  const urlFor = useCallback(async (id) => {
    if (thumbs.current.has(id) || pending.current.has(id)) return;
    pending.current.add(id);
    try {
      thumbs.current.set(id, URL.createObjectURL(await api.content(id)));
      bump((n) => n + 1);
    } finally {
      pending.current.delete(id);
    }
  }, []);

  useEffect(() => {
    Promise.all([api.operations(), api.images()])
      .then(([ops, imgs]) => {
        setOperations(ops);
        setImages(imgs);
        if (imgs.length) setSelectedId(imgs[0].imageId);
      })
      .catch((e) => setError(e.message));
    const cache = thumbs.current;
    return () => cache.forEach((u) => URL.revokeObjectURL(u));
  }, []);

  useEffect(() => {
    images.forEach((img) => urlFor(img.imageId).catch(() => {}));
  }, [images, urlFor]);

  // Live preview: re-render on the server whenever the operation, its settings or the mask change.
  useEffect(() => {
    if (!selected || !operation) {
      setPreviewUrl(null);
      return;
    }
    const controller = new AbortController();
    const timer = setTimeout(async () => {
      setPreviewing(true);
      try {
        const blob = await api.preview(selected.imageId, {
          operation: operation.name,
          params,
          maskImageId: maskId || null,
        }, controller.signal);
        setPreviewUrl((old) => { if (old) URL.revokeObjectURL(old); return URL.createObjectURL(blob); });
        setError('');
      } catch (e) {
        if (e.name !== 'AbortError') setError(e.message);
      } finally {
        if (!controller.signal.aborted) setPreviewing(false);
      }
    }, 220);
    return () => { clearTimeout(timer); controller.abort(); };
  }, [selected, operation, params, maskId]);

  function chooseOperation(name) {
    const op = operations.find((o) => o.name === name);
    setOpName(name);
    setParams(defaultsFor(op));
    if (!op?.preservesDimensions) setMaskId('');
  }

  function selectImage(id) {
    setSelectedId(id);
    setMaskId('');
    setNotice('');
  }

  async function upload(files) {
    setError('');
    for (const file of files) {
      try {
        const meta = await api.upload(file);
        setImages((list) => [meta, ...list]);
        setSelectedId(meta.imageId);
      } catch (e) {
        setError(`${file.name}: ${e.message}`);
      }
    }
  }

  async function save() {
    if (!selected || !operation) return;
    setSaving(true);
    try {
      const meta = await api.apply(selected.imageId, { operation: operation.name, params, maskImageId: maskId || null });
      setImages((list) => [meta, ...list]);
      setSelectedId(meta.imageId);
      setOpName(null);
      setMaskId('');
      setNotice(`Saved as ${meta.name}`);
    } catch (e) {
      setError(e.message);
    } finally {
      setSaving(false);
    }
  }

  async function remove(id) {
    try {
      await api.remove(id);
      setImages((list) => list.filter((i) => i.imageId !== id));
      if (selectedId === id) setSelectedId(null);
      if (maskId === id) setMaskId('');
    } catch (e) {
      setError(e.message);
    }
  }

  const maskCandidates = useMemo(() => images.filter((i) =>
    selected && i.imageId !== selected.imageId && i.width === selected.width && i.height === selected.height),
  [images, selected]);

  const parentName = selected?.parentId ? images.find((i) => i.imageId === selected.parentId)?.name : null;

  return (
    <div className="workspace">
      <header className="topbar">
        <span className="brand">Lightbox</span>
        <span className="who">{user}</span>
        <button className="link" onClick={onSignOut}>Sign out</button>
      </header>

      <Gallery
        images={images}
        thumbs={thumbs.current}
        selectedId={selectedId}
        onSelect={selectImage}
        onUpload={upload}
        onDelete={remove}
      />

      <section className="stage-area" aria-label="Image">
        {selected ? (
          <>
            <Stage
              originalUrl={thumbs.current.get(selected.imageId)}
              resultUrl={operation ? previewUrl : null}
              comparable={operation?.preservesDimensions ?? false}
              busy={previewing}
            />
            <p className="caption">
              {selected.name}, {selected.width} × {selected.height}
              {selected.operation && parentName && <> — {selected.operation} of {parentName}</>}
            </p>
          </>
        ) : (
          <div className="empty">
            <p>Add an image to start editing.</p>
            <p className="muted">PNG, JPEG, BMP or GIF, up to 20 MB.</p>
          </div>
        )}
        {(error || notice) && (
          <p className={error ? 'toast error' : 'toast'} role={error ? 'alert' : 'status'}>{error || notice}</p>
        )}
      </section>

      <OperationPanel
        operations={operations}
        operation={operation}
        params={params}
        onChoose={chooseOperation}
        onParam={(name, value) => setParams((p) => ({ ...p, [name]: value }))}
        maskCandidates={maskCandidates}
        maskId={maskId}
        onMask={setMaskId}
        onSave={save}
        saving={saving}
        disabled={!selected}
      />
    </div>
  );
}
