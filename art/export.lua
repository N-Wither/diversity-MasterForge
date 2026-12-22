-- aseprite -b art/parts.aseprite --script art/export.lua
local fs = app.fs
local sprite = assert(app.sprite, "Open parts.aseprite first")
local dir = fs.filePath(sprite.filename)
local csv = app.params.csv or fs.joinPath(dir, "parts_mapping.csv")
local output = app.params.output or fs.joinPath(dir, "..", "src", "main", "resources",
    "assets", "masterforge", "textures", "item")
local size = 16
local sheet = Image(sprite.width, sprite.height, ColorMode.RGB)
sheet:drawSprite(sprite, app.frame and app.frame.frameNumber or 1)

-- Validate the complete mapping before writing any files. Paths are resource IDs.
local jobs, seen = {}, {}
local row = 0
for line in io.lines(csv) do
    local col = 0
    line = line:gsub("^\239\187\191", "")
    for field in (line .. ","):gmatch("([^,]*),") do
        local name = field:match("^%s*(.-)%s*$")
        name = name:match('^"(.*)"$') or name
        name = name:gsub("%.png$", "")
        if name ~= "" then
            local cell = string.format("%s:%d:%d ", csv, row + 1, col + 1)
            assert(name:match("^[a-z0-9_./%-]+$") and not name:match("^/")
                and not name:match("/$") and not name:find("//", 1, true), cell .. "invalid path " .. name)
            for segment in name:gmatch("[^/]+") do
                assert(segment ~= "." and segment ~= "..", cell .. "invalid directory")
            end
            assert(not seen[name], cell .. "duplicate " .. name)
            seen[name] = true
            local x, y = col * size, row * size
            assert(x + size <= sprite.width and y + size <= sprite.height, cell .. "outside sheet")
            local tile = Image(sheet, Rectangle(x, y, size, size))
            if tile:isEmpty() and app.params.empty ~= "write" then
                print(cell .. "transparent, skipped " .. name)
            else
                table.insert(jobs, { image = tile, path = fs.joinPath(output, name .. ".png") })
            end
        end
        col = col + 1
    end
    row = row + 1
end

for _, job in ipairs(jobs) do
    fs.makeAllDirectories(fs.filePath(job.path))
    job.image:saveAs(job.path)
    assert(fs.isFile(job.path), "Failed to save " .. job.path)
end
print(string.format("Exported %d tiles to %s", #jobs, output))
