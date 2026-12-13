import { useRef, useState } from 'react';

export default function Gallery({ images, thumbs, selectedId, onSelect, onUpload, onDelete }) {
  const input = useRef(null);
  const [dragging, setDragging] = useState(false);

  function drop(e) {
    e.preventDefault();
    setDragging(false);
    if (e.dataTransfer.files.length) onUpload([...e.dataTransfer.files]);
  }

  return (
    <aside
      className={dragging ? 'gallery dragging' : 'gallery'}
      onDragOver={(e) => { e.preventDefault(); setDragging(true); }}
      onDragLeave={() => setDragging(false)}
      onDrop={drop}
      aria-label="Your images"
    >
      <button className="primary add" onClick={() => input.current.click()}>Add images</button>
      <input ref={input} type="file" accept="image/png,image/jpeg,image/bmp,image/gif" multiple hidden
             onChange={(e) => { onUpload([...e.target.files]); e.target.value = ''; }} />
      <p className="muted small">Or drop files here.</p>

      <ul className="thumbs">
        {images.map((img) => (
          <li key={img.imageId} className={img.imageId === selectedId ? 'thumb selected' : 'thumb'}>
            <button className="thumb-pick" onClick={() => onSelect(img.imageId)} aria-pressed={img.imageId === selectedId}>
              <span className="thumb-img">
                {thumbs.get(img.imageId) && <img src={thumbs.get(img.imageId)} alt="" />}
              </span>
              <span className="thumb-name">{img.name}</span>
              <span className="thumb-meta">{img.operation ? `${img.operation}` : 'Original'}</span>
            </button>
            <button className="thumb-delete" onClick={() => onDelete(img.imageId)} aria-label={`Delete ${img.name}`}>×</button>
          </li>
        ))}
      </ul>
    </aside>
  );
}
