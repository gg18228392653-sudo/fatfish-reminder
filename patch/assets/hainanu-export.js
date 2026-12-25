(function (nonce) {
    'use strict';
    if (typeof window.__fatfishStopHainanExport === 'function') window.__fatfishStopHainanExport();
    const bindings = [];
    window.__fatfishStopHainanExport = stop;
    const timetable = '/jsxsd/xskb/xskb_list.do';
    const exportPath = '/jsxsd/xskb/xskb_print.do';
    const maxBytes = 2 * 1024 * 1024;
    const installed = new WeakSet();
    let port;
    let active;

    function report(payload) {
        port.postMessage(JSON.stringify(payload));
    }

    function stop() {
        window.removeEventListener('message', onConnect);
        for (const dispose of bindings) dispose();
        bindings.length = 0;
        if (active) {
            active.abort();
            active = null;
        }
        if (port) port.close();
    }

    function onConnect(event) {
        if (event.data !== nonce || event.ports.length !== 1) return;
        window.removeEventListener('message', onConnect);
        port = event.ports[0];
        port.onmessage = event => {
            if (event.data === 'close') stop();
            if (event.data === 'reset' && active) {
                active.abort();
                active = null;
            }
        };
        scan(document);
        report({type: 'ready'});
    }

    function scan(doc) {
        try {
            if (!doc || doc.location.origin !== location.origin || installed.has(doc)) return;
            installed.add(doc);
            if (doc.location.pathname === timetable) {
                doc.addEventListener('click', onExport, true);
                bindings.push(() => doc.removeEventListener('click', onExport, true));
            }
            const attachFrame = frame => {
                if (!frame.matches('iframe,frame')) return;
                const load = () => scan(frame.contentDocument);
                frame.addEventListener('load', load);
                bindings.push(() => frame.removeEventListener('load', load));
                scan(frame.contentDocument);
            };
            doc.querySelectorAll('iframe,frame').forEach(attachFrame);
            const observer = new MutationObserver(records => {
                for (const record of records) for (const node of record.addedNodes) {
                    if (node.nodeType !== 1) continue;
                    attachFrame(node);
                    node.querySelectorAll('iframe,frame').forEach(attachFrame);
                }
            });
            observer.observe(doc.documentElement, {childList: true, subtree: true});
            bindings.push(() => observer.disconnect());
        } catch (_) { /* The login iframe can be on a different origin. */ }
    }

    function onExport(event) {
        const button = event.target.closest('button,input,a');
        if (!event.isTrusted || !button || button.id === 'dc'
                || !/^\s*(?:return\s+)?print\(\s*this\s*\)\s*;?\s*$/.test(button.getAttribute('onclick') || '')) return;
        const doc = button.ownerDocument;
        if (!doc.getElementById('FormPrint') || !doc.getElementById('zc') || !doc.getElementById('xnxq01id')) return;
        event.preventDefault();
        event.stopImmediatePropagation();
        if (active) return;
        download(doc, button);
    }

    function getExportUrl(doc, button, semester) {
        const form = doc.getElementById('FormPrint');
        const weeks = doc.getElementById('zc');
        const selected = weeks.selectedIndex;
        const originalSubmit = Object.getOwnPropertyDescriptor(form, 'submit');
        let url;
        // Let the school's handler construct the URL, including its current display options.
        // Capture the POST and restore the displayed week without firing a change event.
        Object.defineProperty(form, 'submit', {configurable: true, value: () => {
            if (form.method !== 'post' || form.elements.length !== 0) throw new Error('form');
            url = new URL(form.action);
        }});
        try {
            weeks.value = '';
            if (weeks.selectedIndex < 0) throw new Error('weeks');
            doc.defaultView.print(button);
        } finally {
            weeks.selectedIndex = selected;
            if (originalSubmit) Object.defineProperty(form, 'submit', originalSubmit);
            else delete form.submit;
        }
        if (!url || url.origin !== location.origin || url.pathname !== exportPath
                || url.searchParams.get('xnxq01id') !== semester || url.searchParams.get('zc') !== '') throw new Error('url');
        return url;
    }

    async function download(doc, button) {
        const semester = doc.getElementById('xnxq01id').value;
        let url;
        try { url = getExportUrl(doc, button, semester); }
        catch (_) { report({type: 'error', code: 'form'}); return; }
        const controller = new AbortController();
        active = controller;
        report({type: 'start', semester});
        const timer = setTimeout(() => controller.abort(), 25000);
        try {
            const response = await doc.defaultView.fetch(url, {
                method: 'POST', headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: '', credentials: 'same-origin', redirect: 'error', cache: 'no-store', signal: controller.signal
            });
            if (response.status !== 200 || !response.body || /(?:html|json)/i.test(response.headers.get('content-type') || '')) {
                throw new Error('response');
            }
            if (Number(response.headers.get('content-length')) > maxBytes) throw new Error('size');
            const reader = response.body.getReader();
            let total = 0;
            while (true) {
                const part = await reader.read();
                if (active !== controller) return;
                if (part.done) break;
                total += part.value.length;
                if (total > maxBytes) throw new Error('size');
                for (let i = 0; i < part.value.length; i += 8192) {
                    const bytes = part.value.subarray(i, i + 8192);
                    report({type: 'chunk', data: btoa(String.fromCharCode.apply(null, bytes))});
                }
            }
            if (!doc.defaultView || doc.defaultView.document !== doc
                    || !doc.getElementById('xnxq01id') || doc.getElementById('xnxq01id').value !== semester) throw new Error('changed');
            report({type: 'end'});
        } catch (error) {
            if (active === controller) report({type: 'error', code: error.message});
        } finally {
            clearTimeout(timer);
            controller.abort();
        }
    }

    window.addEventListener('message', onConnect);
})(__NATIVE_NONCE__);
