import { useCallback, useRef, useState } from 'react';

/**
 * Shows the original image, with the processed result laid over its left part.
 * The divider can be dragged or moved with the arrow keys.
 */
export default function Stage({ originalUrl, resultUrl, comparable, busy }) {
  const [split, setSplit] = useState(50);
  const frame = useRef(null);

  const moveTo = useCallback((clientX) => {
    const rect = frame.current.getBoundingClientRect();
    setSplit(Math.min(100, Math.max(0, ((clientX - rect.left) / rect.width) * 100)));
  }, []);

  function startDrag(e) {
    e.preventDefault();
    e.currentTarget.setPointerCapture(e.pointerId);
    moveTo(e.clientX);
  }

  function onKey(e) {
    const step = e.shiftKey ? 10 : 2;
    if (e.key === 'ArrowLeft') setSplit((s) => Math.max(0, s - step));
    if (e.key === 'ArrowRight') setSplit((s) => Math.min(100, s + step));
  }

  if (!originalUrl) return <div className="stage loading" />;

  // Operations that change the size (rotate, crop, histogram...) can't be overlaid, so show the result alone.
  if (resultUrl && !comparable) {
    return (
      <div className={busy ? 'stage busy' : 'stage'}>
        <img className="stage-img" src={resultUrl} alt="Result" />
        <span className="corner right">Result</span>
      </div>
    );
  }

  return (
    <div className={busy ? 'stage busy' : 'stage'}>
      <div className="compare" ref={frame}>
        <img className="stage-img" src={originalUrl} alt="Original" draggable={false} />
        {resultUrl && (
          <>
            <img className="stage-img overlay" src={resultUrl} alt="Result" draggable={false}
                 style={{ clipPath: `inset(0 ${100 - split}% 0 0)` }} />
            <div
              className="divider"
              style={{ left: `${split}%` }}
              role="slider"
              tabIndex={0}
              aria-label="Compare before and after"
              aria-valuemin={0}
              aria-valuemax={100}
              aria-valuenow={Math.round(split)}
              onPointerDown={startDrag}
              onPointerMove={(e) => e.buttons && moveTo(e.clientX)}
              onKeyDown={onKey}
            >
              <span className="knob" />
            </div>
            <span className="corner left">After</span>
            <span className="corner right">Before</span>
          </>
        )}
      </div>
    </div>
  );
}
