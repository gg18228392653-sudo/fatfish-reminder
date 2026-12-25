(function () {
  'use strict';
  var courses = [], warnings = [], seen = Object.create(null), documents = [], textCache = new WeakMap(), ownTextCache = new WeakMap();
  var budget = 0, visited = 0, tableCount = 0, cellCount = 0, frameCount = 0, recognizedCount = 0;
  var tablesToParse = [], schoolTimes = [], timeList = [];
  function warn(message) { if (warnings.length < 100 && warnings.indexOf(message) < 0) warnings.push(message); }
  function bytes(value) {
    var size = 0;
    for (var i = 0; i < value.length; i++) {
      var c = value.charCodeAt(i);
      if (c < 128) size++; else if (c < 2048) size += 2;
      else if (c >= 55296 && c <= 56319 && i + 1 < value.length && value.charCodeAt(i + 1) >= 56320 && value.charCodeAt(i + 1) <= 57343) { size += 4; i++; }
      else size += 3;
    }
    return size;
  }
  function text(node, depth, own) {
    if (!node) return '';
    var cache = own ? ownTextCache : textCache;
    if (cache.has(node)) return cache.get(node);
    if (++visited > 100000 || (depth || 0) > 128) throw new Error('课表节点或嵌套超过总预算');
    var result = '';
    if (node.nodeType === 3) {
      result = node.nodeValue || ''; if (!textCache.has(node) && !ownTextCache.has(node)) budget += bytes(result);
      if (budget > 2097152) throw new Error('表格文本超过2MB总预算');
    } else if (node.nodeType === 1) {
      var tag = node.tagName.toUpperCase();
      if (tag === 'LI' && /(?:^|\s)qz-toolitiplists(?:\s|$)/.test(node.getAttribute('class') || '')) result = '';
      if (/^(INPUT|TEXTAREA|SELECT|OPTION|BUTTON|SCRIPT|STYLE|NOSCRIPT|TEMPLATE|TABLE)$/.test(tag)) return '';
      if (tag === 'BR' || tag === 'HR') return tag === 'HR' ? '\n---\n' : '\n';
      var children = node.childNodes || [];
      for (var i = 0; i < children.length; i++) {
        var child = children[i];
        if (own && child.nodeType === 1 && /(?:^|\s)kbcontent(?:\s|$)/.test(child.getAttribute('class') || '')) continue;
        result += text(child, (depth || 0) + 1, own);
      }
      var title = normalize(node.getAttribute('title') || '').replace(/[:：]$/, '');
      if (/(?:^|\s)qz-tooltipContent-title(?:\s|$)/.test(node.getAttribute('class') || '')) title = '课程名称';
      var bitmap=node.getAttribute('zc')||'';if(/^[01]{1,60}$/.test(bitmap)){var marked=[];for(var wi=0;wi<bitmap.length;wi++)if(bitmap.charAt(wi)==='1')marked.push(wi+1);if(marked.length)result+='\n周次：'+marked.join('周,')+'周\n';}
      if (/^(学分|学时|总学时|课程学分|课程性质|课程属性|课程类别|通知单编号|网课群号)$/.test(title)) result = '';
      if(/^(?:分组|教学班|教学班号|班级|行政班|上课班级|班号)$/.test(title))title='班级';
      if(title==='选课人数'){var rows=result.split(/\n+/).map(clean).filter(Boolean),parts=[];for(var ri=0;ri<rows.length;ri++)if(weeks(rows[ri]).length||/\[[^\]]*节\]/.test(rows[ri]))parts.push(rows[ri]);if(parts.length){result=parts.join('\n');title='周次';}else result='';}
      var visible = clean(result), fullName = clean(title).replace(/^(?:课程名称|课程名|课程)\s*[:：]\s*/, '');
      if (/(?:\.{3}|…)$/.test(visible) && fullName.indexOf(visible.replace(/(?:\.{3}|…)$/, '').trim()) === 0 && fullName.length > visible.length) result = fullName;
      if (/^(课程名称|课程名|课程|老师|教师|任课教师|授课教师|教室|上课地点|地点|地址|上课地址|教学场地|班级|分组|教学班|教学班号|行政班|上课班级|班号|上课周次|周次|周次\(节次\)|节次|上课节次)$/.test(title)) {
        var label = /^(老师|教师|任课教师|授课教师)$/.test(title) ? '教师' : /^(教室|上课地点|地点|地址|上课地址|教学场地)$/.test(title) ? '教室' : /^(班级|分组|教学班|教学班号|行政班|上课班级|班号)$/.test(title) ? '班级' : /^(上课周次|周次|周次\(节次\))$/.test(title) ? '周次' : /^(节次|上课节次)$/.test(title) ? '节次' : title;
        result = '\n' + label + '：' + result + '\n';
      } else if (/^(DIV|P|LI|TR|H[1-6])$/.test(tag)||/(?:^|\s)qz-tooltipContent-detailitem(?:\s|$)/.test(node.getAttribute('class')||'')) result = '\n' + result + '\n';
    }
    cache.set(node, result);
    return result;
  }
  function clean(value) { return value.replace(/[\u200b-\u200f\u202a-\u202e\u2060-\u206f\ufeff]/g, '').replace(/\u00a0/g, ' ').replace(/\r/g, '').trim(); }
  function identity(value, compact) {
    var v = clean(value); if (v.normalize) v = v.normalize('NFKC');
    return compact ? v.replace(/\s+/g, '') : v.replace(/\s+/g, ' ');
  }
  function normalize(value) { return clean(value).replace(/[–—－]/g, '-').replace(/～/g, '~').replace(/：/g, ':').replace(/（/g, '(').replace(/）/g, ')').replace(/【/g, '[').replace(/】/g, ']').replace(/单双周/g,'周'); }
  function weekday(value) {
    var v = clean(value), match = /^(?:星期|周|礼拜)([一二三四五六日天])(?:\s|[（(]|$)/.exec(v);
    if (match) return match[1] === '天' ? 7 : '一二三四五六日'.indexOf(match[1]) + 1;
    var english = /^(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday|Mon|Tue|Wed|Thu|Fri|Sat|Sun)(?:\s|$)/i.exec(v);
    return english ? ['mon','tue','wed','thu','fri','sat','sun'].indexOf(english[1].slice(0, 3).toLowerCase()) + 1 : 0;
  }
  function nodeList(value) {
    var v = value.replace(/\s/g, ''), m = /^(\d{1,3})(?:([-~至到])(\d{1,3})|((?:[,，、]\d{1,3})+))?$/.exec(v);
    if (!m) return null;
    var a = +m[1], b = m[3] ? +m[3] : a;
    if (m[4]) {
      var values = v.split(/[,，、]/).map(Number);
      for (var i = 1; i < values.length; i++) if (values[i] !== values[i - 1] + 1) return null;
      b = values[values.length - 1];
    }
    return a >= 1 && b >= a && b <= 100 ? {from:a,to:b} : null;
  }
  function nodes(value, allowBare) {
    var normalized=normalize(value), explicit=/^(?:(?:上午|下午|晚上|晚间|早晨|中午)\s*)?节次\s*[:：]/.test(normalized), v=normalized.replace(/^(?:(?:上午|下午|晚上|晚间|早晨|中午)\s*)?(?:节次\s*[:：]?\s*)?/, '').replace(/第([一二三四五六七八九十])节/, function (_, n) { return '第' + ('一二三四五六七八九十'.indexOf(n) + 1) + '节'; });
    var m = /^(?:第\s*)?(\d{1,3}(?:\s*[-~至到,，、]\s*\d{1,3})*)\s*(?:小节|节)?(?=\s*(?:\(|$)|\s+\d{1,2}[:：.．])/.exec(v);
    var marked=explicit || /(?:小节|节)(?=\s*(?:\(|$)|\s+\d{1,2}[:：.．])/.test(v) || /\([^)]*小节\)/.test(v) || /\s+\d{1,2}[:：.．]\s*\d{2}/.test(v);
    return m && (marked || allowBare && /^\d{1,3}(?:\s*[-~至到,，、]\s*\d{1,3})*$/.test(v)) ? nodeList(m[1]) : null;
  }
  function clock(value) {
    var m = /^(\d{1,2})\s*[:：.．]\s*(\d{2})$/.exec(clean(value));
    if (!m || +m[1] > 23 || +m[2] > 59) return null;
    return ('0' + (+m[1])).slice(-2) + ':' + m[2];
  }
  function timePairs(value) {
    var re = /(^|[^\d:.．])(\d{1,2}\s*[:：.．]\s*\d{2})\s*(?:[-~至到～–—－]|\n)\s*(\d{1,2}\s*[:：.．]\s*\d{2})(?![\d:.．])/g, result = [], m;
    while ((m = re.exec(value))) {
      var start = clock(m[2]), end = clock(m[3]);
      if (start && end && start < end) result.push({start:start,end:end});
    }
    return result;
  }
  function times(value) { var pairs = timePairs(value); return pairs.length === 1 ? pairs[0] : null; }
  function saveTime(range, time) {
    if (!range || !time) return;
    for (var i = 0; i < schoolTimes.length; i++) {
      var old = schoolTimes[i];
      if (old.from === range.from && old.to === range.to) {
        if (old.start !== time.start || old.end !== time.end) { old.conflict = true; warn('学校第' + range.from + '-' + range.to + '节存在不同作息时间，需核对'); }
        return;
      }
    }
    schoolTimes.push({from:range.from,to:range.to,start:time.start,end:time.end});
  }
  function exactRange(range) {
    if (!range) return null;
    var solutions = [], checked = Object.create(null), attempts = 0;
    for (var direct = 0; direct < schoolTimes.length; direct++) {
      var conflict = schoolTimes[direct];
      if (conflict.conflict && conflict.from >= range.from && conflict.to <= range.to) return null;
    }
    function walk(node, start, end, depth) {
      if (depth > 100 || solutions.length > 1) return;
      var state = node + '/' + start + '/' + end;
      if (checked[state]) return;
      checked[state] = true;
      if (++attempts > 20000) throw new Error('学校作息时间组合超过总预算');
      if (node > range.to) {
        var key = start + '-' + end;
        if (!solutions.some(function (s) { return s.key === key; })) solutions.push({start:start,end:end,key:key});
        return;
      }
      for (var i = 0; i < schoolTimes.length; i++) {
        var t = schoolTimes[i];
        if (!t.conflict && t.from === node && t.to <= range.to && (!end || t.start >= end)) walk(t.to + 1, start || t.start, t.end, depth + 1);
      }
    }
    walk(range.from, null, null, 0);
    if (solutions.length === 1) return {start:solutions[0].start,end:solutions[0].end};
    if (solutions.length > 1) warn('学校第' + range.from + '-' + range.to + '节时间组合有冲突，需核对');
    return null;
  }
  function scanTimes(table) {
    var rows = table.rows, previous = [], scannedCells = 0;
    if (rows.length > 500) return;
    for (var ri = 0; ri < rows.length; ri++) {
      var cells = rows[ri].cells, range = null, conflict = false, joined = '', current = [], rowHasTimes = false;
      for(var ti=0;ti<cells.length;ti++)if(times(clean(text(cells[ti])))){rowHasTimes=true;break;}
      for (var ci = 0; ci < cells.length; ci++) {
        if (++scannedCells > 20000) throw new Error('学校作息单元格超过总预算');
        var v = clean(text(cells[ci]));
        if (v.length > 1000 || weeks(v).length) { current.push(null); continue; }
        joined += v + '\n';
        var n = nodes(v,rowHasTimes), t = times(v);
        current.push(cells[ci].colSpan === 1 && !t ? n : null);
        if (previous.length === cells.length && previous.filter(Boolean).length >= 2 && previous[ci] && cells[ci].colSpan === 1 && t && !n) saveTime(previous[ci], t);
        if (n) {
          if (range && (range.from !== n.from || range.to !== n.to)) conflict = true;
          range = range || n;
          saveTime(n, t);
        }
      }
      if (range && !conflict) saveTime(range, times(joined));
      previous = current;
    }
  }
  function weeks(value) {
    var result = [], lines = normalize(value).split(/\n/);
    var labeled = lines.filter(function (line) { return /^周次(?:\(节次\))?\s*[:：]/.test(clean(line)); });
    if (labeled.length) lines = labeled;
    for (var i = 0; i < lines.length; i++) {
      if (/^(?:教师|老师|任课教师|授课教师|教室|地点|上课地点|地址|上课地址|教学场地)\s*[:：]/.test(clean(lines[i]))) continue;
      var labeledWeek=/^周次(?:\(节次\))?\s*[:：]\s*(.+)$/.exec(clean(lines[i]));
      if(labeledWeek&&!/周/.test(labeledWeek[1])){var literal=labeledWeek[1].replace(/\[[^\]]*节\]/g,'').trim();if(/^\d{1,2}(?:\s*[-~至到,，、]\s*\d{1,2})*(?:\s*\([单双雙]\))?$/.test(literal)){result.push(literal+'周');continue;}}
      var matches = lines[i].match(/(?:第\s*)?\d{1,2}(?:\s*[-~至到]\s*\d{1,2})?(?:\s*[,，、]\s*\d{1,2}(?:\s*[-~至到]\s*\d{1,2})?)*\s*(?:\(\s*(?:[单双雙]\s*)?周\s*\)|[单双雙]?周)(?:\s*\(?\s*[单双雙]\s*周?\s*\)?)?/g) || [];
      result = result.concat(matches);
    }
    return result;
  }
  function bracketNodes(value) {
    var re = /\[\s*([^\[\]\n]*?)\s*节\s*\]/g, m, found = null;
    while ((m = re.exec(value))) {
      var next = nodeList(m[1]);
      if (!next || (found && (found.from !== next.from || found.to !== next.to))) return false;
      found = next;
    }
    return found;
  }
  function strongChunks(value) {
    var parts = normalize(value).split(/(?:\n\s*)?-{3,}[^\S\n]*(?:\n|$)/), result = [];
    for (var pi = 0; pi < parts.length; pi++) {
      var lines = parts[pi].split(/\n+/).map(clean).filter(Boolean), start = 0, previousWeek = -1;
      for (var li = 0; li < lines.length; li++) {
        if (li > start && /^(课程名称|课程名|课程)\s*[:：]/.test(lines[li])) {
          if (lines.slice(start,li).some(function (v) { return weeks(v).length; })) { result.push(lines.slice(start,li).join('\n')); start=li; previousWeek=-1; }
        }
        if (weeks(lines[li]).length) {
          if (previousWeek >= start) {
            var between = lines.slice(previousWeek+1,li), plain=[];
            for(var bi=0;bi<between.length;bi++)if(!/^(?:教师|老师|任课教师|授课教师|教室|地点|上课地点|地址|周次|节次|时间|学分|学时|课程性质|课程属性)\s*[:：]|^\[.*节\]$/.test(between[bi])&&!timePairs(between[bi]).length)plain.push(previousWeek+1+bi);
            if(plain.length>=3){var boundary=plain[plain.length-2];result.push(lines.slice(start,boundary).join('\n'));start=boundary;}
          }
          previousWeek=li;
        }
      }
      if(start<lines.length)result.push(lines.slice(start).join('\n'));
    }
    return result;
  }
  function hasCourseText(value) {
    var lines = value.split(/\n+/).map(clean).filter(Boolean), name = false;
    for (var i = 0; i < lines.length; i++) {
      if (weeks(lines[i]).length) return name;
      if (!/^(?:教师|老师|任课教师|授课教师|教室|地点|上课地点|地址|上课地址|教学场地|班级|分组|教学班|教学班号|行政班|班号|周次|节次|时间)\s*[:：]/.test(lines[i]) && !/^(?:[（(]\s*)?(?:海甸|儋州|城西|桂林洋)?\s*(?:[男女]\s*)?\d{1,2}\s*(?:班|班级|教学班)[）)]?$/.test(lines[i]) && !nodes(lines[i]) && !timePairs(lines[i]).length) name = true;
    }
    return false;
  }
  function courseText(node) {
    var own = clean(text(node, 0, true));
    if (hasCourseText(own)) return own;
    var nested = node.querySelectorAll('.kbcontent');
    for (var i = 0; i < nested.length; i++) if (hasCourseText(clean(text(nested[i], 0, true)))) return '';
    var full = clean(text(node));
    return hasCourseText(full) ? full : '';
  }
  function courseName(value) {
    var lines=value.split(/\n+/).map(clean).filter(Boolean);
    for(var i=0;i<lines.length;i++){var m=/^(?:课程名称|课程名|课程)\s*[:：]\s*(.+)$/.exec(lines[i]);if(m)return identity(m[1],true);if(weeks(lines[i]).length)break;if(/^(?:(?:海甸|儋州|城西|桂林洋)?\s*)?(?:[男女]\s*)?\d{1,2}\s*(?:班|班级|教学班)$/.test(lines[i])||/^(?:班级|分组|教学班|教学班号|行政班|班号)\s*[:：]/.test(lines[i]))continue;if(!/^(?:教师|老师|任课教师|授课教师|教室|地点|周次|节次|时间|学分|学时)\s*[:：]/.test(lines[i]))return identity(lines[i],true);}return '';
  }
  function chunks(cell, value, strong) {
    var tips=cell.querySelectorAll('li.qz-toolitiplists'),result=[];
    if(tips.length){for(var i=0;i<tips.length;i++){var t=clean(text(tips[i]));if(t)result.push(t);}return result;}
    var selected=cell.querySelectorAll('.kbcontent'),covered=[];
    var own=strong&&clean(text(cell,0,true));if(own&&hasCourseText(own)){result=result.concat(strongChunks(own));covered.push({node:cell,name:courseName(own)});}
    for(var si=0;si<selected.length;si++){
      var specific=courseText(selected[si]);if(!specific)continue;var name=courseName(specific),parent=selected[si].parentNode,skip=false;
      while(parent){for(var ci=0;ci<covered.length;ci++)if(covered[ci].node===parent&&covered[ci].name===name){skip=true;break;}if(skip||parent===cell)break;parent=parent.parentNode;}
      if(!skip){result=result.concat(strongChunks(specific));covered.push({node:selected[si],name:name});}
    }
    return result.length?result:strongChunks(value);
  }
  function weekRanges(matches) {
    var selected=Object.create(null);
    for(var i=0;i<matches.length;i++){
      var token=normalize(matches[i]).replace(/第/g,'').replace(/\s/g,''),parity=0,m;
      m=/\((单|双|雙|周|整周)\)$/.exec(token)||/([单双雙])周?$/.exec(token);
      if(m){parity=(m[1]==='单'?1:(m[1]==='周'||m[1]==='整周'?0:2));token=token.slice(0,m.index);}
      var plain=token.replace(/周/g,'');var range=/^(\d{1,2})(?:[-~至到](\d{1,2}))?$/.exec(plain);if(!range)continue;
      var first=+range[1],last=range[2]?+range[2]:first;if(first<1||last<first||last>60)continue;
      if(parity===0&&range[2]){for(var wk=first;wk<=last;wk++)selected[wk]=1;}else for(var week=first;week<=last;week++)if(!parity||week%2===(parity===1?1:0))selected[week]=1;
    }
    var weeks=Object.keys(selected).map(Number).sort(function(x,y){return x-y;}),result=[];
    for(var i=0;i<weeks.length;i++){var from=weeks[i],to=from;while(i+1<weeks.length&&weeks[i+1]===to+1)to=weeks[++i];result.push({from:from,to:to});}
    return result;
  }
  function sectionRanges(value) {
    var v=normalize(value), re=/\[\s*([^\[\]\n]*?)\s*(?:小节|节)\s*\]/g,m,lists=[];
    while((m=re.exec(v)))lists.push(m[1]);
    if(!lists.length){var lines=v.split(/\n+/);for(var li=0;li<lines.length;li++){var line=clean(lines[li]),range='(\\d{1,3}(?:\\s*[-~至到,，、]\\s*\\d{1,3})*)';m=new RegExp('^节次\\s*[:：]\\s*(?:第\\s*)?'+range+'\\s*(?:(?:小节|节))?$').exec(line)||new RegExp('^第\\s*'+range+'\\s*(?:小节|节)$').exec(line)||new RegExp('^'+range+'\\s*(?:小节|节)$').exec(line);if(m){lists.push(m[1]);break;}}}
    if(!lists.length)return null;
    var values=[];
    for(var i=0;i<lists.length;i++)for(var part of lists[i].replace(/\s/g,'').split(/[,，、]/)){
      var pair=/^(\d{1,3})(?:[-~至到](\d{1,3}))?$/.exec(part);if(!pair)return [];
      var from=+pair[1],to=pair[2]?+pair[2]:from;if(from<1||to<from||to>100)return [];
      for(var n=from;n<=to;n++)if(values.indexOf(n)<0)values.push(n);
    }
    values.sort(function(a,b){return a-b;});var ranges=[];
    for(var i=0;i<values.length;i++){var range={from:values[i],to:values[i]};while(i+1<values.length&&values[i+1]===range.to+1)range.to=values[++i];ranges.push(range);}return ranges;
  }
  function parseBlock(value, day, range, rowTimes, strong) {
    var v=normalize(value).replace(/([ \t]+)(?=(?:课程名称|课程名|课程|教师|老师|任课教师|授课教师|教室|地点|上课地点|地址|上课地址|教学场地|周次)\s*[:：])/g,'\n');
    if(!v||/^(?:无课|空|暂无|[-—]+)$/.test(v))return;
    var lines=v.split(/\n+/).map(clean).filter(Boolean),name='',common={teachers:[],rooms:[]},beforeWeeks=[],schedules=[],active=null,field='';
    function add(list,value){value=clean(value);if(value&&list.indexOf(value)<0)list.push(value);}
    function classOnly(value){var v=normalize(value).replace(/^\((.*)\)$/,'$1');return /^(?:\(?(?:海甸|儋州|城西|桂林洋)\)?\s*)?(?:[男女]\s*)?(?:\d{1,3}\s*(?:班|班级|教学班)|[男女]班|模块\s*\d{1,3})$/.test(v)||/^(?:班级|分组|教学班|教学班号|行政班|上课班级|班号)\s*[:：]/.test(v);}
    function roomLike(value){var v=clean(value);return /^(?:Room|R|教室|地点|上课地点|地址)\s*[:：]?\s*[A-Za-z0-9一二三四五六七八九十]+$/i.test(v)||/^(?:\(?(?:海甸|儋州|城西|桂林洋)\)?\s*)?\d{1,2}[-楼]\d{2,4}[A-Z]?$/i.test(v)||/^(?:\(?(?:海甸|儋州|城西|桂林洋)\)?\s*)?(?:第一|第二|第三)?运动场[A-Z]?$/i.test(v)||/^(?:海甸)?网络教学\S*/.test(v)||/^[一-鿿A-Za-z ]{2,30}(?:校区|楼|馆)\s*\S+$/.test(v);}
    function displayTeacher(value){return clean(value).replace(/(?:[，,、；;\s]+|[（(])(?:(?:[（(](?:海甸|儋州|城西|桂林洋)[）)]\s*)|(?:(?:海甸|儋州|城西|桂林洋)\s*))?(?:[男女]\s*)?\d{1,2}\s*(?:班|班级|教学班)[）)]?$/,'').trim();}
    for(var i=0;i<lines.length;i++){
      var line=lines[i],m,week=weeks(line);
      if((m=/^(?:课程名称|课程名|课程)\s*[:：]\s*(.+)$/.exec(line))){name=clean(m[1]);field='';continue;}
      if((m=/^(?:班级|教学班|教学班号|行政班|上课班级|班号|分组)\s*[:：]\s*(.*)$/.exec(line))){if(/^分组/.test(line)&&roomLike(m[1]))add((active||common).rooms,m[1]);field='class';continue;}
      if(classOnly(line)){field='';continue;}
      if((m=/^(?:教师|老师|任课教师|授课教师)\s*[:：]\s*(.*)$/.exec(line))){if(!classOnly(m[1])&&!roomLike(m[1]))add((active||common).teachers,displayTeacher(m[1]));field='teacher';continue;}
      if((m=/^(?:教室|地点|上课地点|地址|上课地址|教学场地)\s*[:：]\s*(.*)$/.exec(line))){add((active||common).rooms,m[1]);field='room';continue;}
      if(week.length){active={week:week.join(','),section:sectionRanges(line),time:times(line),teachers:[],rooms:[],unmarked:[]};schedules.push(active);field='';continue;}
      if(/^(?:学分|学时|总学时|课程学分|课程性质|课程属性|课程类别|通知单编号|网课群号)\s*[:：]/.test(line)){field='';continue;}
      var sections=sectionRanges(line),time=times(line);
      if(sections){if(active){active.section=sections;if(time)active.time=time;}field='';continue;}
      if(time){if(active)active.time=time;field='';continue;}
      if(/^(?:周次|节次|时间|星期)\s*[:：]?\s*$/.test(line)||clock(line))continue;
      if(field==='teacher'){if(roomLike(line))add((active||common).rooms,line);else add((active||common).teachers,displayTeacher(line));continue;}
      if(field==='room'){add((active||common).rooms,line);continue;}
      if(field==='class')continue;
      add(active?active.unmarked:beforeWeeks,line);
    }
    if(!name&&beforeWeeks.length)name=beforeWeeks.shift();
    function candidates(lines){return lines.filter(function(x){var k=identity(x,true),n=identity(name,true);return k!==n&&!(k.indexOf('...')===k.length-3&&k.length>3&&n.indexOf(k.slice(0,-3))===0);});}
    var before=candidates(beforeWeeks),roomCandidates=before.filter(roomLike),teacherCandidates=before.filter(function(x){return !roomLike(x);});
    if(!common.rooms.length&&roomCandidates.length===1)add(common.rooms,roomCandidates[0]);
    if(!common.teachers.length&&teacherCandidates.length===1)add(common.teachers,displayTeacher(teacherCandidates[0]));
    if(!name||name.length>200){warn('存在无法识别名称的课程块，请核对原课表');return;}
    if(!schedules.length){warn('课程“'+name+'”缺少明确周次，未提取');return;}
    for(var si=0;si<schedules.length;si++){
      var schedule=schedules[si],sections=schedule.section||(schedules.length===1?sectionRanges(v):null)||[range],weekSegments=weekRanges(schedule.week.split(/\s*,\s*(?=(?:第\s*)?\d)/));
      var remainder=candidates(schedule.unmarked),rooms=remainder.filter(roomLike);
      if(!schedule.rooms.length&&rooms.length===1)add(schedule.rooms,rooms[0]);
      var scheduleRoom=(schedule.rooms.length?schedule.rooms:common.rooms).join(' ');
      if(!scheduleRoom&&remainder.length===1&&!/^(?:Teacher|Instructor)\b/i.test(remainder[0]))scheduleRoom=remainder[0];
      var teacherText=(schedule.teachers.length?schedule.teachers:common.teachers).join('、');
      if(!teacherText)warn('课程“'+name+'”教师待核对');
      if(!weekSegments.length){warn('课程“'+name+'”周次超出范围或无法识别，未提取');continue;}
      for(var wi=0;wi<weekSegments.length;wi++)for(var ni=0;ni<sections.length;ni++){
        var section=sections[ni],segment=weekSegments[wi];if(!section||section.to<section.from){warn('课程“'+name+'”缺少明确节次，未提取');continue;}
        var weekText=segment.from===segment.to?segment.from+'周':segment.from+'-'+segment.to+'周';
        var course={name:name,teacher:teacherText.slice(0,200),room:scheduleRoom.slice(0,300),day:day,startNode:section.from,step:section.to-section.from+1,startWeek:segment.from,endWeek:segment.to,type:0,weekText:weekText};
        var exact=schedule.time||(schedules.length===1&&sections.length===1?times(v):null);if(exact){course.start=exact.start;course.end=exact.end;}
        var key=JSON.stringify([identity(name,false),identity(teacherText,true),identity(scheduleRoom,true),day,section.from,section.to,weekText,course.start||'',course.end||'']);
        if(!seen[key]){if(courses.length>=500)throw new Error('识别课程超过500条总预算');seen[key]=true;courses.push(course);}
      }
    }
  }
  function parseListTable(table) {
    var rows=table.rows,headers=null,header=-1;
    function column(value){var key=normalize(value).replace(/[\s:：()（）]/g,'').toLowerCase();
      if(/^(课程名称|课程名|科目|coursename|course|name)$/.test(key))return 'name';
      if(/^(教师|老师|任课教师|授课教师|teacher|instructor)$/.test(key))return 'teacher';
      if(/^(教室|上课地点|教学地点|地点|地址|room|classroom|location)$/.test(key))return 'room';
      if(/^(星期|上课星期|星期几|周几|day|weekday|dayofweek)$/.test(key))return 'day';
      if(/^(周次|上课周次|教学周|weeks|week)$/.test(key))return 'weeks';
      if(/^(节次|上课节次|小节|上课时间|时间|period|periods|nodes|sections)$/.test(key))return 'section';
      return '';}
    for(var ri=0;ri<Math.min(rows.length,20);ri++){var cols=Object.create(null);for(var ci=0;ci<rows[ri].cells.length;ci++){var kind=column(clean(text(rows[ri].cells[ci])));if(kind)cols[kind]=ci;}if(cols.name!==undefined&&cols.day!==undefined&&cols.weeks!==undefined&&cols.section!==undefined){headers=cols;header=ri;break;}}
    if(!headers)return false;recognizedCount++;
    for(var ri=header+1;ri<rows.length;ri++){
      var cells=rows[ri].cells;
      function value(key){var index=headers[key];return index===undefined||!cells[index]?'':clean(text(cells[index]));}
      var name=value('name'),dayText=normalize(value('day')),day=weekday(dayText);if(!day){var match=/^(?:星期|周)?\s*([一二三四五六日天1-7])$/.exec(dayText);if(match)day=/^[1-7]$/.test(match[1])?+match[1]:(match[1]==='天'?7:'一二三四五六日'.indexOf(match[1])+1);}
      if(!name||!day)continue;var section=value('section'),week=value('weeks');if(!week)continue;
      var content='课程：'+name+'\n教师：'+value('teacher')+'\n周次：'+week+'\n节次：'+section+'\n教室：'+value('room');
      parseBlock(content,day,nodes(section),times(section),false);
    }
    return true;
  }
  function tableHeader(table) {
    var rows=table.rows;
    for(var ri=0;ri<Math.min(rows.length,20);ri++){var result=Object.create(null),unique=[],col=0;
      for(var ci=0;ci<rows[ri].cells.length;ci++){var cell=rows[ri].cells[ci],day=weekday(clean(text(cell)));if(day&&Math.max(1,+cell.colSpan||1)===1){result[col]=day;if(unique.indexOf(day)<0)unique.push(day);}col+=Math.max(1,+cell.colSpan||1);}
      if(unique.length>=3&&Object.keys(result).length===unique.length)return {days:result,width:col};
    }return null;
  }
  function sharedHeader(table,width) {
    var parent=table.parentNode;
    for(var level=0;parent&&level<4;level++,parent=parent.parentNode){if(!parent.querySelectorAll)continue;var siblings=parent.querySelectorAll('table'),found=null,ambiguous=false;
      for(var i=0;i<siblings.length;i++){if(siblings[i]===table)continue;var header=tableHeader(siblings[i]);if(header&&header.width===width){if(found&&JSON.stringify(found)!==JSON.stringify(header.days))ambiguous=true;found=header.days;}}
      if(found&&!ambiguous)return found;
    }return null;
  }
  function parseTable(table) {
    var rows = table.rows, grid = [], cache = [];
    if (rows.length > 500) { warn('已跳过超过500行的表格'); return; }
    for (var r = 0; r < rows.length; r++) {
      grid[r] = grid[r] || [];
      var cells = rows[r].cells, col = 0;
      for (var ci = 0; ci < cells.length; ci++) {
        if (++cellCount > 20000) throw new Error('表格单元格超过总预算');
        while (grid[r][col]) col++;
        var cell = cells[ci], rs = Math.max(1, +cell.rowSpan || 1), cs = Math.max(1, +cell.colSpan || 1);
        if (col + cs > 64 || rs > 500 || r + rs > rows.length) throw new Error('表格跨行跨列超出范围');
        var origin = {cell:cell,row:r,col:col,rs:rs,cs:cs,value:clean(text(cell))};
        cache.push(origin);
        for (var y = r; y < r + rs; y++) { grid[y] = grid[y] || []; for (var x = col; x < col + cs; x++) { if (grid[y][x]) throw new Error('表格跨行跨列重叠'); grid[y][x] = origin; } }
        col += cs;
      }
    }
    var header = -1, days = Object.create(null);
    for (var hr = 0; hr < grid.length; hr++) {
      var candidate = Object.create(null), unique = [];
      for (var hc = 0; hc < grid[hr].length; hc++) {
        var item = grid[hr][hc], d = item ? weekday(item.value) : 0;
        if (d && item.cs === 1) { candidate[hc] = d; if (unique.indexOf(d) < 0) unique.push(d); }
      }
      if (unique.length >= 3 && Object.keys(candidate).length === unique.length) { header = hr; days = candidate; break; }
    }
    if (header < 0) {
      var width=0;for(var gi=0;gi<grid.length;gi++)width=Math.max(width,grid[gi].length);var borrowed=sharedHeader(table,width);
      if(borrowed){days=borrowed;header=-1;}else{
        var marked=table.querySelectorAll('[name=kbDataTd]');if(marked.length){var first=marked[0].parentNode,row=first&&first.children,dayStart=0;while(row&&dayStart<row.length&&row[dayStart].getAttribute('name')!=='kbDataTd')dayStart++;if(row){for(var dc=dayStart;dc<Math.min(row.length,dayStart+7);dc++)days[dc]=dc-dayStart+1;}header=-1;}
        else{parseListTable(table);return;}
      }
    }
    recognizedCount++;
    function rowInfo(index) {
      var info = null, t = null, rowHasTimes = false;
      for(var ti=0;ti<grid[index].length;ti++){var candidate=grid[index][ti];if(candidate&&!weeks(candidate.value).length&&times(candidate.value)){rowHasTimes=true;break;}}
      for (var x = 0; x < grid[index].length; x++) {
        if (days[x]) continue;
        var o = grid[index][x];
        if (!o || o.value.length > 1000 || weeks(o.value).length) continue;
        var next = nodes(o.value,rowHasTimes);
        if (next && info && (info.from !== next.from || info.to !== next.to)) return {nodes:null,time:null};
        info = info || next; t = t || times(o.value);
      }
      return {nodes:info,time:t};
    }
    for (var row = header + 1; row < grid.length; row++) { var rowTime = rowInfo(row); saveTime(rowTime.nodes, rowTime.time); }
    for (var oi = 0; oi < cache.length; oi++) {
      var originCell = cache[oi];
      if (originCell.row <= header || !days[originCell.col] || !originCell.value) continue;
      if (originCell.cs !== 1) { warn('部分课程横跨多个星期列，未提取'); continue; }
      var begin = rowInfo(originCell.row), finish = rowInfo(originCell.row + originCell.rs - 1);
      var range = begin.nodes && finish.nodes ? {from:begin.nodes.from,to:finish.nodes.to} : begin.nodes || finish.nodes;
      var rt = begin.time && finish.time ? {start:begin.time.start,end:finish.time.end} : null;
      var strong = /^(table1|kbtable|timetable)$/.test(table.id) || originCell.cell.getAttribute('name')==='kbDataTd' || !!originCell.cell.querySelector('.kbcontent') || !!originCell.cell.querySelector('li.qz-toolitiplists');
      var blocks = chunks(originCell.cell, originCell.value, strong);
      for (var bi = 0; bi < blocks.length; bi++) parseBlock(blocks[bi], days[originCell.col], range, rt, strong);
    }
  }
  function scan(doc, depth) {
    if (documents.indexOf(doc) >= 0) return;
    if (depth > 8 || documents.length >= 32) throw new Error('同源框架层级或数量超过总预算');
    documents.push(doc);
    var tables = doc.querySelectorAll('table');
    tableCount += tables.length;
    if (tableCount > 50) throw new Error('页面表格超过50个总预算');
    for (var ti = 0; ti < tables.length; ti++) { scanTimes(tables[ti]); tablesToParse.push(tables[ti]); }
    var frames = doc.querySelectorAll('iframe,frame');
    frameCount += frames.length;
    if (frameCount > 32) throw new Error('页面框架超过32个总预算');
    for (var fi = 0; fi < frames.length; fi++) {
      var child;
      try { child = frames[fi].contentDocument; if (!child && frames[fi].contentWindow) child = frames[fi].contentWindow.document; }
      catch (error) { warn('部分框架跨源，浏览器禁止读取，未提取其中课表'); continue; }
      if (!child || !child.documentElement) { warn('部分框架尚未加载，未提取其中课表'); continue; }
      scan(child, depth + 1);
    }
  }
  try {
    scan(document, 0);
    for (var ti = 0; ti < tablesToParse.length; ti++) parseTable(tablesToParse[ti]);
    for (var ci = 0; ci < courses.length; ci++) {
      var course = courses[ci], range = {from:course.startNode,to:course.startNode+course.step-1};
      var exact = !course.start && exactRange(range);
      if (exact) { course.start = exact.start; course.end = exact.end; }
      if (!course.start) warn('课程“' + course.name + '”缺少第' + range.from + '-' + range.to + '节的准确上课时间，请补充学校作息');
    }
    for (var si = 0; si < schoolTimes.length; si++) {
      var t = schoolTimes[si];
      if (!t.conflict && t.from === t.to) timeList.push({node:t.from,start:t.start,end:t.end});
    }
    timeList.sort(function (a,b) { return a.node-b.node; });
  }
  catch (error) { courses = []; timeList = []; warn(error.message || '课表识别失败'); }
  if (!courses.length) warn(recognizedCount ? '未识别到有明确星期、节次和周次的课表课程' : '当前页面及可读取框架内未找到含星期列的课表');
  var output = JSON.stringify({courses:courses,timeList:timeList,requireExactTimes:true,warnings:warnings});
  if (bytes(output) > 2097152) output = JSON.stringify({courses:[],warnings:['识别结果超过2MB总预算']});
  return output;
})()
