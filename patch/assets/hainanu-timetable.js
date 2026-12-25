(() => {
    const docs = [document];
    for (let index = 0; index < docs.length && index < 16; index++) {
        for (const frame of docs[index].querySelectorAll('iframe,frame')) {
            if (!frame.getClientRects().length || frame.ownerDocument.defaultView.getComputedStyle(frame).visibility === 'hidden') continue;
            try { if (frame.contentDocument && !docs.includes(frame.contentDocument)) docs.push(frame.contentDocument); } catch (_) {}
        }
    }
    const clean = text => text.normalize('NFKC').trim();
    const courseDoc = docs.find(d => d.querySelector('#zc') && d.querySelector('#timetable'));
    const fail = message => JSON.stringify({error: message});
    if (!courseDoc) return fail('请登录后打开「培养管理 → 我的课表 → 学期课表」。');
    if (courseDoc.querySelector('#zc').value !== '') return fail('请把海大课表的「周次」切换为「全部」，等网页刷新后再识别。');
    const table = courseDoc.querySelector('#timetable');
    const rows = Array.from(table.rows);
    const weekdays = '一二三四五六日';
    const header = rows.findIndex(row => Array.from(row.cells).filter(cell => /^星期[一二三四五六日]$/.test(clean(cell.innerText))).length === 7);
    if (header < 0) return fail('未找到海大课表的星期表头，请刷新后重试。');
    const days = Array.from(rows[header].cells).map(cell => {
        const text = clean(cell.innerText);
        return /^星期[一二三四五六日]$/.test(text) ? weekdays.indexOf(text[2]) + 1 : 0;
    });
    const sectionTimes = ['07:40-08:25','08:35-09:20','09:45-10:30','10:40-11:25',
        '14:30-15:15','15:25-16:10','16:35-17:20','17:30-18:15','19:20-20:05','20:15-21:00','21:10-21:55'];
    const courses = [], warnings = new Set();
    let missing = 0;
    const visible = node => {
        const style = node.ownerDocument.defaultView.getComputedStyle(node);
        return node.getClientRects().length && style.display !== 'none' && style.visibility !== 'hidden';
    };
    for (const row of rows.slice(header + 1)) {
        if (row.cells.length !== days.length) continue;
        const label = clean(row.cells[0].innerText);
        const rowNodes = label.match(/\((\d+(?:[,、]\d+)*)\s*(?:小节)?\)/);
        const rowTime = label.match(/(\d\d:\d\d)\s*[-—–]\s*(\d\d:\d\d)/);
        if (!rowNodes || !rowTime) continue;
        const nodes = rowNodes[1].split(/[,、]/).map(Number);
        const rowFirst = nodes[0], rowLast = nodes[nodes.length - 1];
        for (let col = 0; col < days.length; col++) {
            if (!days[col]) continue;
            for (const block of Array.from(row.cells[col].children).filter(n => n.classList.contains('kbcontent') && visible(n))) {
                let entries = [];
                const finish = () => {
                    if (!entries.length) return;
                    const fields = entries;
                    entries = [];
                    const field = predicate => fields.find(([title]) => predicate(title))?.[1] || '';
                    const plan = field(title => /^周次(?:\(节次\))?$/.test(title));
                    const name = field(title => !title || /^(课程名称|课程)$/.test(title));
                    if (!name || !plan) { missing++; return; }
                    const match = plan.match(/^([0-9,、\-–— ]+)\s*(?:\(周\)|周)\s*\[(\d+(?:\s*[-–—]\s*\d+)*)节\]$/);
                    if (!match) { missing++; return; }
                    const section = match[2].split(/\s*[-–—]\s*/).map(Number);
                    const first = section[0], last = section[section.length - 1];
                    if (section.length > 2 && section.some((node, index) => node !== first + index)) { missing++; return; }
                    if (first < rowFirst || last > rowLast || first > last) { missing++; return; }
                    let start = rowTime[1], end = rowTime[2];
                    if (first !== rowFirst || last !== rowLast) {
                        if (sectionTimes[rowFirst - 1]?.startsWith(start) && sectionTimes[rowLast - 1]?.endsWith(end)) {
                            start = sectionTimes[first - 1].slice(0, 5);
                            end = sectionTimes[last - 1].slice(6);
                        } else {
                            warnings.add(`第 ${first === last ? first : first + '–' + last} 节的逐节时间未在网页列出，暂用 ${start}–${end}，请核对。`);
                        }
                    }
                    courses.push({name, teacher: field(t => /^教师$|^老师$/.test(t)), room: field(t => /^教室$|^地点$/.test(t)),
                        day: days[col], startNode: first, endNode: last, weekText: match[1].replace(/、/g, ',') + '周', start, end});
                };
                for (const node of block.childNodes) {
                    if (node.nodeType === 3 && /^\s*-{4,}/.test(node.textContent)) finish();
                    if (node.nodeType !== 1 || !visible(node)) continue;
                    if (node.tagName === 'HR') finish();
                    if (!/^(FONT|SPAN)$/.test(node.tagName)) continue;
                    const title = clean(node.getAttribute('title') || '');
                    if (title && !/^(教师|老师|周次(?:\(节次\))?|教室|地点|课程名称|课程)$/.test(title)) continue;
                    const value = clean(node.innerText);
                    if (value) entries.push([title, value]);
                }
                finish();
            }
        }
    }
    if (missing) return fail('部分海大课格的节次无法核对。请使用页面上方「导出」的 .xls 文件，以免漏导。');
    if (!courses.length || courses.length > 500) return fail('未找到可导入的排课，请核对学年学期和周次。');
    return JSON.stringify({courses, warnings: [...warnings], requireExactTimes: true, source: 'hainanu-semester-grid'});
})()
